package cn.zyh.data.serviceimpl;

import cn.zyh.data.dao.mapper.LogMapper;
import cn.zyh.data.entity.Log;
import cn.zyh.data.service.ILogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 系统日志 服务层实现
 * @author 郑为中
 */
@Service
public class ILogServiceImpl extends ServiceImpl<LogMapper, Log> implements ILogService {

}
