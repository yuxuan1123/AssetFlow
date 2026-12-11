package cn.zyh.data.controller;

import cn.zyh.basics.log.LogType;
import cn.zyh.basics.log.SystemLog;
import cn.zyh.basics.utils.PageUtil;
import cn.zyh.basics.utils.ResultUtil;
import cn.zyh.basics.baseVo.PageVo;
import cn.zyh.basics.baseVo.Result;
import cn.zyh.data.entity.Log;
import cn.zyh.data.service.ILogService;
import cn.zyh.data.utils.ZyhNullUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/**
 * 系统日志
 * @author 郑为中
 */
@RestController
@Api(tags = "日志管理接口")
@RequestMapping("/zyh/log")
@Transactional
public class LogController{

    @Autowired
    private ILogService iLogService;

    @SystemLog(about = "查询日志", type = LogType.DATA_CENTER,doType = "LOG-01")
    @RequestMapping(value = "/getAllByPage", method = RequestMethod.GET)
    @ApiOperation(value = "查询日志")
    public Result<Object> getAllByPage(@ModelAttribute Log log, @ModelAttribute PageVo page){
        QueryWrapper<Log> qw = new QueryWrapper<>();
        if(!ZyhNullUtils.isNull(log.getName())) {
            qw.like("name",log.getName());
        }
        if(log.getLogType() != null) {
            qw.eq("log_type",log.getLogType());
        }
        if(!ZyhNullUtils.isNull(log.getUsername())) {
            qw.like("username",log.getUsername());
        }
        if(!ZyhNullUtils.isNull(log.getIp())) {
            qw.like("ip",log.getIp());
        }
        if(!ZyhNullUtils.isNull(log.getStartDate())) {
            qw.ge("create_time",log.getStartDate());
            qw.le("create_time",log.getEndDate());
        }
        return ResultUtil.data(iLogService.page(PageUtil.initMpPage(page),qw));
    }
}
