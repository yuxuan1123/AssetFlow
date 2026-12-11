package cn.zyh.data.serviceimpl;

import cn.zyh.data.dao.mapper.UserMapper;
import cn.zyh.data.entity.User;
import cn.zyh.data.service.IUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 用户 服务层实现
 * @author 郑为中
 */
@Service
public class IUserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

}
