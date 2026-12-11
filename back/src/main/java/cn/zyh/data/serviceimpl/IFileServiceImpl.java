package cn.zyh.data.serviceimpl;

import cn.zyh.data.dao.mapper.FileMapper;
import cn.zyh.data.entity.File;
import cn.zyh.data.service.IFileService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 系统文件 服务层实现
 * @author 郑为中
 */
@Service
public class IFileServiceImpl extends ServiceImpl<FileMapper, File> implements IFileService {

}
