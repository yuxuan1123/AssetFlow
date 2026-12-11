package cn.zyh.data.serviceimpl;

import cn.zyh.data.dao.mapper.DictDataMapper;
import cn.zyh.data.entity.DictData;
import cn.zyh.data.service.IDictDataService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 数据字典值 服务层实现
 * @author 郑为中
 */
@Service
public class IDictDataServiceImpl extends ServiceImpl<DictDataMapper, DictData> implements IDictDataService {

}
