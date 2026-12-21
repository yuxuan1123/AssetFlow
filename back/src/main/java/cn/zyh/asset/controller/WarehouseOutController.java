package cn.zyh.asset.controller;

import cn.hutool.core.date.DateUtil;
import cn.zyh.asset.entity.AssetsType;
import cn.zyh.asset.entity.WarehouseOut;
import cn.zyh.asset.service.IAssetsTypeService;
import cn.zyh.asset.service.IWarehouseOutService;
import cn.zyh.basics.baseVo.PageVo;
import cn.zyh.basics.baseVo.Result;
import cn.zyh.basics.log.LogType;
import cn.zyh.basics.log.SystemLog;
import cn.zyh.basics.utils.PageUtil;
import cn.zyh.basics.utils.ResultUtil;
import cn.zyh.basics.utils.SecurityUtil;
import cn.zyh.data.entity.User;
import cn.zyh.data.utils.ZyhNullUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * @author 张宇恒
 */
@RestController
@Api(tags = "资产出库单")
@RequestMapping("/zyh/warehouseOut")
@Transactional
public class WarehouseOutController {

    @Autowired
    private IWarehouseOutService iWarehouseOutService;

    @Autowired
    private IAssetsTypeService iAssetsTypeService;

    @Autowired
    private SecurityUtil securityUtil;

    @SystemLog(about = "查询资产出库单", type = LogType.DATA_CENTER,doType = "ASSET-OUT-01")
    @ApiOperation(value = "查询资产出库单")
    @RequestMapping(value = "/getByPage", method = RequestMethod.GET)
    public Result<IPage<WarehouseOut>> getByPage(@ModelAttribute WarehouseOut warehouseOut, @ModelAttribute PageVo page){
        QueryWrapper<WarehouseOut> qw = new QueryWrapper<>();
        if(!ZyhNullUtils.isNull(warehouseOut.getNature())) {
            qw.eq("nature", warehouseOut.getNature());
        }
        if(!ZyhNullUtils.isNull(warehouseOut.getAssetName())) {
            qw.like("asset_name", warehouseOut.getAssetName());
        }
        if(!ZyhNullUtils.isNull(warehouseOut.getRecipients())) {
            qw.like("recipients", warehouseOut.getRecipients());
        }
        IPage<WarehouseOut> data = iWarehouseOutService.page(PageUtil.initMpPage(page),qw);
        for (WarehouseOut wh : data.getRecords()) {
            AssetsType assetsType = iAssetsTypeService.getById(wh.getAssetId());
            if(assetsType != null) {
                wh.setExistNumber(assetsType.getExistingNumber().add(wh.getNumber()));
            } else {
                wh.setExistNumber(BigDecimal.ZERO);
            }

        }
        return new ResultUtil<IPage<WarehouseOut>>().setData(data);
    }

    @SystemLog(about = "查询我的资产出库单", type = LogType.DATA_CENTER,doType = "ASSET-OUT-02")
    @ApiOperation(value = "查询我的资产出库单")
    @RequestMapping(value = "/getByMyPage", method = RequestMethod.GET)
    public Result<IPage<WarehouseOut>> getByMyPage(@ModelAttribute WarehouseOut warehouseOut, @ModelAttribute PageVo page){
        QueryWrapper<WarehouseOut> qw = new QueryWrapper<>();
        if(!ZyhNullUtils.isNull(warehouseOut.getNature())) {
            qw.eq("nature", warehouseOut.getNature());
        }
        if(!ZyhNullUtils.isNull(warehouseOut.getAssetName())) {
            qw.like("asset_name", warehouseOut.getAssetName());
        }
        if(!ZyhNullUtils.isNull(warehouseOut.getRecipients())) {
            qw.like("recipients", warehouseOut.getRecipients());
        }
        qw.eq("recipients_id",securityUtil.getCurrUser().getId());
        IPage<WarehouseOut> data = iWarehouseOutService.page(PageUtil.initMpPage(page),qw);
        for (WarehouseOut wh : data.getRecords()) {
            AssetsType assetsType = iAssetsTypeService.getById(wh.getAssetId());
            wh.setExistNumber(assetsType.getExistingNumber().add(wh.getNumber()));
        }
        return new ResultUtil<IPage<WarehouseOut>>().setData(data);
    }

    @SystemLog(about = "新增资产出库单", type = LogType.DATA_CENTER,doType = "ASSET-OUT-03")
    @ApiOperation(value = "新增资产出库单")
    @RequestMapping(value = "/insert", method = RequestMethod.POST)
    public Result<WarehouseOut> insert(WarehouseOut warehouseOut){
        warehouseOut.setAuditStatus(0);
        warehouseOut.setAuditTime("");
        boolean saveFlag = saveAssetNumber(warehouseOut, false);
        if(!saveFlag) {
            return ResultUtil.error("手慢啦!库存不足!");
        }
        if(ZyhNullUtils.isNull(warehouseOut.getRecipientsId())) {
            User currUser = securityUtil.getCurrUser();
            warehouseOut.setRecipientsId(currUser.getId());
            warehouseOut.setRecipients(currUser.getNickname());
        }
        if(iWarehouseOutService.saveOrUpdate(warehouseOut)){
            return new ResultUtil<WarehouseOut>().setData(warehouseOut);
        }
        return ResultUtil.error();
    }

    @SystemLog(about = "删除资产出库单", type = LogType.DATA_CENTER,doType = "ASSET-OUT-04")
    @ApiOperation(value = "删除资产出库单")
    @RequestMapping(value = "/delByIds", method = RequestMethod.POST)
    public Result<Object> delByIds(@RequestParam String[] ids){
        for(String id : ids){
            WarehouseOut warehouseOut = iWarehouseOutService.getById(id);
            // 只有审核通过的出库单在审核时扣减过库存，删除时才需要把数量回补，未审核/已驳回的单据从未扣减
            if(warehouseOut != null && Objects.equals(1, warehouseOut.getAuditStatus())){
                AssetsType assetsType = iAssetsTypeService.getById(warehouseOut.getAssetId());
                if(assetsType != null) {
                    // 出库单删除之后的库存 = 现有库存 + 出库单的资产数量
                    assetsType.setExistingNumber(assetsType.getExistingNumber().add(warehouseOut.getNumber()));
                    iAssetsTypeService.saveOrUpdate(assetsType);
                }
            }
            iWarehouseOutService.removeById(id);
        }
        return ResultUtil.success();
    }

    @ApiOperation(value = "审核资产出库单")
    @RequestMapping(value = "/returnFx", method = RequestMethod.GET)
    public Result<Object> returnFx(@RequestParam String id,@RequestParam Integer message){
        WarehouseOut wo = iWarehouseOutService.getById(id);
        if(wo == null) {
            return ResultUtil.error("出库单不存在");
        }
        if(!Objects.equals(0, wo.getAuditStatus())) {
            return ResultUtil.error("该出库单已审核,请勿重复审核!");
        }
        if(Objects.equals(1,message)) {
            boolean saveFlag = saveAssetNumber(wo,true);
            if(!saveFlag) {
                return ResultUtil.error("手慢啦!库存不足!");
            }
        }
        wo.setAuditStatus(message);
        wo.setAuditTime(DateUtil.now());
        iWarehouseOutService.saveOrUpdate(wo);
        return ResultUtil.success();
    }

    @ApiOperation(value = "资产出库出库处理")
    private boolean saveAssetNumber(WarehouseOut warehouseOut,Boolean saveFlag) {
        WarehouseOut oldWarehouseOut = iWarehouseOutService.getById(warehouseOut.getId());
        BigDecimal oldNumber = BigDecimal.ZERO;
        if(oldWarehouseOut != null){
            oldNumber = oldWarehouseOut.getNumber();
        }
        // outNumber 要出库的数量
        BigDecimal outNumber = warehouseOut.getNumber();
        AssetsType oldAssetsType = iAssetsTypeService.getById(warehouseOut.getAssetId());
        if(oldAssetsType != null){
            // newNumber 出库后还有的数量 = 仓库原本还有的数量 - 出库单的出库数量
            BigDecimal newNumber = oldAssetsType.getExistingNumber().subtract(outNumber);
            if(newNumber.compareTo(BigDecimal.ZERO) > -1){
                if(saveFlag) {
                    oldAssetsType.setExistingNumber(newNumber);
                    iAssetsTypeService.saveOrUpdate(oldAssetsType);
                }
            }else{
                return false;
            }
        }
        return true;
    }
}
