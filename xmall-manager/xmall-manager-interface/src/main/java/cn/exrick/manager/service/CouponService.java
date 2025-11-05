package cn.exrick.manager.service;

import cn.exrick.manager.pojo.TbCoupon;
import cn.exrick.manager.pojo.TbCouponRecord;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 优惠券服务接口
 * @author Exrick
 */
public interface CouponService {

    /**
     * 领取优惠券
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @return 0-成功 1-已领取 2-已抢完 3-失败
     */
    int receiveCoupon(Long userId, Long couponId);

    /**
     * 查询用户优惠券列表
     * @param userId 用户ID
     * @return 优惠券列表
     */
    List<TbCouponRecord> getCouponListByUserId(Long userId);

    /**
     * 查询优惠券详情
     * @param couponId 优惠券ID
     * @return 优惠券详情
     */
    TbCoupon getCouponById(Long couponId);

    /**
     * 减库存
     * @param couponId 优惠券ID
     * @return 是否成功
     */
    boolean reduceStock(Long couponId);

    /**
     * 记录领取日志
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @return 是否成功
     */
    boolean recordCouponReceive(Long userId, Long couponId);
}