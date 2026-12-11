package cn.zyh.asset.serviceimpl;

import cn.zyh.asset.mapper.WarehousingMapper;
import cn.zyh.asset.entity.Warehousing;
import cn.zyh.asset.service.IWarehousingService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 入库管理接口实现
 * @author 郑为中
 */
@Slf4j
@Service
@Transactional
public class IWarehousingServiceImpl extends ServiceImpl<WarehousingMapper, Warehousing> implements IWarehousingService {

}