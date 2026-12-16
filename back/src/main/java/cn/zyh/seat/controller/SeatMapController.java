package cn.zyh.seat.controller;

import cn.hutool.core.util.StrUtil;
import cn.zyh.basics.baseVo.Result;
import cn.zyh.basics.log.LogType;
import cn.zyh.basics.log.SystemLog;
import cn.zyh.basics.utils.ResultUtil;
import cn.zyh.seat.entity.Seat;
import cn.zyh.seat.entity.SeatArea;
import cn.zyh.seat.entity.SeatFloor;
import cn.zyh.seat.service.ISeatAreaService;
import cn.zyh.seat.service.ISeatFloorService;
import cn.zyh.seat.service.ISeatService;
import cn.zyh.seat.vo.SeatFloorVo;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * 座位表
 * @author 张宇恒
 */
@Slf4j
@RestController
@Api(tags = "座位表")
@RequestMapping("/zyh/seatMap")
@Transactional
public class SeatMapController {

    @Autowired
    private ISeatFloorService iSeatFloorService;

    @Autowired
    private ISeatAreaService iSeatAreaService;

    @Autowired
    private ISeatService iSeatService;

    @SystemLog(about = "查询座位表", type = LogType.DATA_CENTER, doType = "SEAT-01")
    @ApiOperation(value = "查询座位表")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public Result<List<SeatFloorVo>> list() {
        List<SeatFloor> floors = iSeatFloorService.list(new QueryWrapper<SeatFloor>().orderByAsc("sort_index"));
        List<SeatFloorVo> result = new ArrayList<>();
        for (SeatFloor floor : floors) {
            SeatFloorVo vo = new SeatFloorVo();
            BeanUtils.copyProperties(floor, vo);
            vo.setAreas(iSeatAreaService.list(new QueryWrapper<SeatArea>().eq("floor_id", floor.getId()).orderByAsc("row_index", "col_index")));
            vo.setSeats(iSeatService.list(new QueryWrapper<Seat>().eq("floor_id", floor.getId()).orderByAsc("row_index", "col_index")));
            result.add(vo);
        }
        return new ResultUtil<List<SeatFloorVo>>().setData(result);
    }

    @SystemLog(about = "修改座位", type = LogType.DATA_CENTER, doType = "SEAT-02")
    @ApiOperation(value = "修改座位")
    @RequestMapping(value = "/updateSeat", method = RequestMethod.POST)
    public Result<Seat> updateSeat(Seat seat) {
        if (StrUtil.isBlank(seat.getId())) {
            return ResultUtil.error();
        }
        if (StrUtil.isBlank(seat.getStatus())) {
            seat.setStatus(StrUtil.isBlank(seat.getOccupant()) ? "free" : "occupied");
        }
        if (iSeatService.updateById(seat)) {
            return new ResultUtil<Seat>().setData(iSeatService.getById(seat.getId()));
        }
        return ResultUtil.error();
    }

    @SystemLog(about = "新增座位", type = LogType.DATA_CENTER, doType = "SEAT-03")
    @ApiOperation(value = "新增座位")
    @RequestMapping(value = "/addSeat", method = RequestMethod.POST)
    public Result<Seat> addSeat(Seat seat) {
        if (StrUtil.isBlank(seat.getFloorId())) {
            return ResultUtil.error();
        }
        if (StrUtil.isBlank(seat.getStatus())) {
            seat.setStatus("free");
        }
        if (StrUtil.isBlank(seat.getSeatType())) {
            seat.setSeatType("standard");
        }
        if (iSeatService.save(seat)) {
            return new ResultUtil<Seat>().setData(seat);
        }
        return ResultUtil.error();
    }

    @SystemLog(about = "删除座位", type = LogType.DATA_CENTER, doType = "SEAT-04")
    @ApiOperation(value = "删除座位")
    @RequestMapping(value = "/delSeat", method = RequestMethod.POST)
    public Result<Object> delSeat(@RequestParam String seatId) {
        iSeatService.removeById(seatId);
        return ResultUtil.success();
    }

    @SystemLog(about = "调整楼层网格", type = LogType.DATA_CENTER, doType = "SEAT-05")
    @ApiOperation(value = "调整楼层网格")
    @RequestMapping(value = "/updateFloor", method = RequestMethod.POST)
    public Result<Object> updateFloor(SeatFloor floor) {
        if (StrUtil.isBlank(floor.getId())) {
            return ResultUtil.error();
        }
        iSeatFloorService.updateById(floor);
        return ResultUtil.success();
    }
}
