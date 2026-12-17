package cn.zyh.data.controller;

import cn.zyh.basics.log.LogType;
import cn.zyh.basics.log.SystemLog;
import cn.zyh.basics.utils.*;
import cn.zyh.data.service.IFileService;
import cn.zyh.data.utils.ZyhFileUtils;
import cn.zyh.basics.baseVo.Result;
import cn.zyh.data.entity.File;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * @author 张宇恒
 */
@RestController
@Api(tags = "文件上传")
@RequestMapping("/zyh/upload")
@Transactional
public class UploadController {

    private static final String FILE_VIEW_URL = "/zyh/file/view/";

    @Autowired
    private ZyhFileUtils zyhFileUtils;

    @Autowired
    private IFileService iFileService;

    @SystemLog(about = "文件上传", type = LogType.DATA_CENTER,doType = "FILE-06")
    @RequestMapping(value = "/file", method = RequestMethod.POST)
    @ApiOperation(value = "文件上传")
    public Result<Object> upload(@RequestParam(required = false) MultipartFile file,@RequestParam(required = false) String base64) {
        if(StrUtil.isNotBlank(base64)){
            file = Base64DecodeMultipartFile.base64Convert(base64);
        }
        String fKey;
        try {
            // 存储名取文件内容的MD5并保留原扩展名，同内容文件天然同名，便于秒传去重
            fKey = DigestUtil.md5Hex(file.getInputStream()) + getExtension(file.getOriginalFilename());
        } catch (IOException e) {
            return ResultUtil.error(e.toString());
        }
        // 同内容文件已存在时直接复用已有地址，不再重复落盘和新增记录
        File existFile = iFileService.getOne(new QueryWrapper<File>().eq("f_key", fKey));
        if (existFile != null && new java.io.File(existFile.getUrl()).exists()) {
            return ResultUtil.data(FILE_VIEW_URL + existFile.getId());
        }
        File f = new File();
        try {
            InputStream inputStream = file.getInputStream();
            String result = zyhFileUtils.inputStreamUpload(inputStream, fKey, file);
            f.setLocation(0);
            f.setName(file.getOriginalFilename());
            f.setSize(file.getSize());
            f.setType(file.getContentType());
            f.setFKey(fKey);
            f.setUrl(result);
            iFileService.saveOrUpdate(f);
        } catch (Exception e) {
            return ResultUtil.error(e.toString());
        }
        // 返回同源相对路径，换机器或部署后依然可访问
        return ResultUtil.data(FILE_VIEW_URL + f.getId());
    }

    private String getExtension(String fileName) {
        if (fileName == null) {
            return "";
        }
        int dotIndex = fileName.lastIndexOf(".");
        return dotIndex < 0 ? "" : fileName.substring(dotIndex);
    }
}
