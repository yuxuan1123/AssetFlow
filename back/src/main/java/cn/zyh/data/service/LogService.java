package cn.zyh.data.service;


import cn.zyh.basics.baseClass.ZyhBaseService;
import cn.zyh.basics.baseVo.SearchVo;
import cn.zyh.data.entity.Log;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 日志接口
 * @author 郑为中
 */
public interface LogService extends ZyhBaseService<Log,String> {

}
