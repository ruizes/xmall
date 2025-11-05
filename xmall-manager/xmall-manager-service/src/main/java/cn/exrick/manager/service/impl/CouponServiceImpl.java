package cn.exrick.manager.service.impl;

import cn.exrick.manager.mapper.TbCouponMapper;
import cn.exrick.manager.mapper.TbCouponRecordMapper;
import cn.exrick.manager.pojo.TbCoupon;
import cn.exrick.manager.pojo.TbCouponExample;
import cn.exrick.manager.pojo.TbCouponRecord;
import cn.exrick.manager.pojo.TbCouponRecordExample;
import cn.exrick.manager.service.CouponService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import redis.clients.jedis.JedisClient;

import java.util.Date;
import java.util.List;

/**
 * 优惠券服务实现类
 * @author Exrick
 */
@Service
@Transactional
public class CouponServiceImpl implements CouponService {

    @Autowired
    private TbCouponMapper couponMapper;

    @Autowired
    private TbCouponRecordMapper couponRecordMapper;

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private JedisClient jedisClient;

    @Override
    public int receiveCoupon(Long userId, Long couponId) {
        // 1. 限流防刷：限制用户1分钟内最多领取1次
        String limitKey = "coupon:limit:" + userId + ":" + couponId;
        String limitCount = jedisClient.get(limitKey);
        if (limitCount != null && Integer.parseInt(limitCount) >= 1) {
            return 3; // 限流
        }

        // 2. 双重校验库存：先查Redis
        String stockKey = "coupon:stock:" + couponId;
        String stockStr = jedisClient.get(stockKey);
        if (stockStr == null || Integer.parseInt(stockStr) <= 0) {
            return 2; // 库存不足
        }

        // 3. 加Redisson公平锁，自动续期
        RLock lock = redissonClient.getFairLock("coupon:lock:" + couponId);
        lock.lock(); // 自动续期，默认30秒
        try {
            // 4. 再次校验库存（数据库）
            TbCoupon coupon = couponMapper.selectByPrimaryKey(couponId);
            if (coupon == null || coupon.getRemainCount() <= 0) {
                return 2; // 库存不足
            }

            // 5. 减Redis库存
            jedisClient.decr(stockKey);

            // 6. 减数据库库存
            boolean reduceResult = reduceStock(couponId);
            if (!reduceResult) {
                jedisClient.incr(stockKey); // 回滚Redis库存
                return 3; // 减库存失败
            }

            // 7. 记录领取日志
            boolean recordResult = recordCouponReceive(userId, couponId);
            if (!recordResult) {
                jedisClient.incr(stockKey); // 回滚Redis库存
                return 3; // 记录失败
            }

            // 8. 设置限流
            jedisClient.setex(limitKey, 60, "1");

            return 0; // 成功
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<TbCouponRecord> getCouponListByUserId(Long userId) {
        TbCouponRecordExample example = new TbCouponRecordExample();
        TbCouponRecordExample.Criteria criteria = example.createCriteria();
        criteria.andUserIdEqualTo(userId);
        return couponRecordMapper.selectByExample(example);
    }

    @Override
    public TbCoupon getCouponById(Long couponId) {
        return couponMapper.selectByPrimaryKey(couponId);
    }

    @Override
    public boolean reduceStock(Long couponId) {
        TbCoupon coupon = couponMapper.selectByPrimaryKey(couponId);
        if (coupon == null || coupon.getRemainCount() <= 0) {
            return false;
        }
        // 乐观锁减库存
        TbCouponExample example = new TbCouponExample();
        TbCouponExample.Criteria criteria = example.createCriteria();
        criteria.andIdEqualTo(couponId);
        criteria.andRemainCountGreaterThan(0); // 确保库存大于0

        TbCoupon updateCoupon = new TbCoupon();
        updateCoupon.setRemainCount(coupon.getRemainCount() - 1);

        int result = couponMapper.updateByExampleSelective(updateCoupon, example);
        return result > 0;
    }

    @Override
    public boolean recordCouponReceive(Long userId, Long couponId) {
        TbCouponRecord record = new TbCouponRecord();
        record.setUserId(userId);
        record.setCouponId(couponId);
        record.setObtainTime(new Date());
        record.setStatus(1); // 1-未使用 2-已使用 3-已过期

        int result = couponRecordMapper.insert(record);
        return result > 0;
    }
}