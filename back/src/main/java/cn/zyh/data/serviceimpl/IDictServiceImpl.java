package cn.zyh.data.serviceimpl;

import cn.zyh.data.dao.mapper.DictMapper;
import cn.zyh.data.entity.Dict;
import cn.zyh.data.service.IDictService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 数据字典 服务层实现
 * @author 郑为中
 */
@Service
public class IDictServiceImpl extends ServiceImpl<DictMapper, Dict> implements IDictService {

}
