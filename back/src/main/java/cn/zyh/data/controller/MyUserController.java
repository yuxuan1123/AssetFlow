package cn.zyh.data.controller;

import cn.zyh.basics.log.LogType;
import cn.zyh.basics.log.SystemLog;
import cn.zyh.basics.utils.PageUtil;
import cn.zyh.basics.utils.ResultUtil;
import cn.zyh.basics.baseVo.PageVo;
import cn.zyh.basics.baseVo.Result;
import cn.zyh.data.entity.User;
import cn.zyh.data.service.IUserService;
import cn.zyh.data.utils.ZyhNullUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/**
 * @author 郑为中
 */
@Slf4j
@RestController
@Api(tags = "mybatis用户接口")
@RequestMapping("/zyh/myUser")
@Transactional
public class MyUserController {

    @Autowired
    private IUserService iUserService;

    @SystemLog(about = "查询用户", type = LogType.DATA_CENTER,doType = "USER-01")
    @RequestMapping(value = "/getByPage", method = RequestMethod.GET)
    @ApiOperation(value = "查询用户")
    public Result<IPage<User>> getByPage(@ModelAttribute User user,@ModelAttribute PageVo page){
        QueryWrapper<User> qw = new QueryWrapper<>();
        if(user.getDepartmentId() != null && !ZyhNullUtils.isNull(user.getDepartmentId())) {
            qw.like("department_id",user.getDepartmentId());
        }
        if(user.getNickname() != null && !ZyhNullUtils.isNull(user.getNickname())) {
            qw.like("nickname",user.getNickname());
        }
        IPage<User> data = iUserService.page(PageUtil.initMpPage(page),qw);
        return new ResultUtil<IPage<User>>().setData(data);
    }
}
