package cn.zyh.data.serviceimpl;

import cn.zyh.data.dao.mapper.UserRoleMapper;
import cn.zyh.data.entity.UserRole;
import cn.zyh.data.service.IUserRoleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户-角色关系 服务层实现
 * @author 郑为中
 */
@Service
public class IUserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole> implements IUserRoleService {

}
