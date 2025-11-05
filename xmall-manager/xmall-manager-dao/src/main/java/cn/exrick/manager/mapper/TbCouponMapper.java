package cn.exrick.manager.mapper;

import cn.exrick.manager.pojo.TbCoupon;
import cn.exrick.manager.pojo.TbCouponExample;
import java.util.List;

public interface TbCouponMapper {
    int countByExample(TbCouponExample example);

    int deleteByExample(TbCouponExample example);

    int deleteByPrimaryKey(Long id);

    int insert(TbCoupon record);

    int insertSelective(TbCoupon record);

    List<TbCoupon> selectByExample(TbCouponExample example);

    TbCoupon selectByPrimaryKey(Long id);

    int updateByExampleSelective(TbCoupon record, TbCouponExample example);

    int updateByExample(TbCoupon record, TbCouponExample example);

    int updateByPrimaryKeySelective(TbCoupon record);

    int updateByPrimaryKey(TbCoupon record);
}
