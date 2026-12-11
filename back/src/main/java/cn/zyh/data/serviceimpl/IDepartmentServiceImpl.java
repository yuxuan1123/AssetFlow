package cn.zyh.data.serviceimpl;

import cn.zyh.data.dao.mapper.DepartmentMapper;
import cn.zyh.data.entity.Department;
import cn.zyh.data.service.IDepartmentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 部门 服务层实现
 * @author 郑为中
 */
@Service
public class IDepartmentServiceImpl extends ServiceImpl<DepartmentMapper, Department> implements IDepartmentService {

}
