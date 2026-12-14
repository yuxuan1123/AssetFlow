package cn.zyh.seat.entity;

import cn.zyh.basics.baseClass.ZyhBaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * 座位楼层里的房间 / 功能区
 * @author 郑为中
 */
@Data
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "a_seat_area")
@TableName("a_seat_area")
@ApiModel(value = "座位功能区")
public class SeatArea extends ZyhBaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "楼层ID")
    private String floorId;

    @ApiModelProperty(value = "区域名称")
    private String label;

    @ApiModelProperty(value = "起始行")
    private Integer rowIndex;

    @ApiModelProperty(value = "起始列")
    private Integer colIndex;

    @ApiModelProperty(value = "行跨度")
    private Integer rowSpan;

    @ApiModelProperty(value = "列跨度")
    private Integer colSpan;
}
