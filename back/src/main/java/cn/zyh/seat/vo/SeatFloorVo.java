package cn.zyh.seat.vo;

import cn.zyh.seat.entity.Seat;
import cn.zyh.seat.entity.SeatArea;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 楼层 + 区域 + 座位，一次返回整张座位表
 * @author 张宇恒
 */
@Data
@ApiModel(value = "座位表楼层")
public class SeatFloorVo {

    @ApiModelProperty(value = "楼层ID")
    private String id;

    @ApiModelProperty(value = "楼层名称")
    private String name;

    @ApiModelProperty(value = "楼层说明")
    private String title;

    @ApiModelProperty(value = "网格行数")
    private Integer gridRows;

    @ApiModelProperty(value = "网格列数")
    private Integer gridCols;

    @ApiModelProperty(value = "单个网格宽度")
    private Double cellW;

    @ApiModelProperty(value = "单个网格高度")
    private Double cellH;

    @ApiModelProperty(value = "座位内缩")
    private Double inset;

    @ApiModelProperty(value = "功能区")
    private List<SeatArea> areas;

    @ApiModelProperty(value = "座位")
    private List<Seat> seats;
}
