package cn.zyh.asset.serviceimpl;

import cn.zyh.asset.mapper.AssetsTypeMapper;
import cn.zyh.asset.entity.AssetsType;
import cn.zyh.asset.service.IAssetsTypeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 资产种类接口实现
 * @author 郑为中
 */
@Slf4j
@Service
@Transactional
public class IAssetsTypeServiceImpl extends ServiceImpl<AssetsTypeMapper, AssetsType> implements IAssetsTypeService {
}