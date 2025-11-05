package cn.exrick.manager.mapper;

import cn.exrick.manager.pojo.TbCouponRecord;
import cn.exrick.manager.pojo.TbCouponRecordExample;
import java.util.List;

public interface TbCouponRecordMapper {
    int countByExample(TbCouponRecordExample example);

    int deleteByExample(TbCouponRecordExample example);

    int deleteByPrimaryKey(Long id);

    int insert(TbCouponRecord record);

    int insertSelective(TbCouponRecord record);

    List<TbCouponRecord> selectByExample(TbCouponRecordExample example);

    TbCouponRecord selectByPrimaryKey(Long id);

    int updateByExampleSelective(TbCouponRecord record, TbCouponRecordExample example);

    int updateByExample(TbCouponRecord record, TbCouponRecordExample recordExample);

    int updateByPrimaryKeySelective(TbCouponRecord record);

    int updateByPrimaryKey(TbCouponRecord record);
}
