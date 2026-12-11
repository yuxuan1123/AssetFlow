package cn.zyh.asset.serviceimpl;

import cn.zyh.asset.mapper.WarehouseOutMapper;
import cn.zyh.asset.entity.WarehouseOut;
import cn.zyh.asset.service.IWarehouseOutService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 出库管理接口实现
 * @author 郑为中
 */
@Slf4j
@Service
@Transactional
public class IWarehouseOutServiceImpl extends ServiceImpl<WarehouseOutMapper, WarehouseOut> implements IWarehouseOutService {

}