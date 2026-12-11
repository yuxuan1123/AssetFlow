package cn.zyh.data.serviceimpl;

import cn.zyh.data.dao.mapper.RolePermissionMapper;
import cn.zyh.data.entity.RolePermission;
import cn.zyh.data.service.IRolePermissionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 角色-菜单关系 服务层实现
 * @author 郑为中
 */
@Service
public class IRolePermissionServiceImpl extends ServiceImpl<RolePermissionMapper, RolePermission> implements IRolePermissionService {

}
