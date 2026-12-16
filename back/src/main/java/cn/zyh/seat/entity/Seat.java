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
 * 座位
 * @author 张宇恒
 */
@Data
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "a_seat")
@TableName("a_seat")
@ApiModel(value = "座位")
public class Seat extends ZyhBaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "楼层ID")
    private String floorId;

    @ApiModelProperty(value = "座位编号")
    private String code;

    @ApiModelProperty(value = "起始行")
    private Integer rowIndex;

    @ApiModelProperty(value = "起始列")
    private Integer colIndex;

    @ApiModelProperty(value = "行跨度")
    private Integer rowSpan;

    @ApiModelProperty(value = "列跨度")
    private Integer colSpan;

    @ApiModelProperty(value = "座位类型")
    private String seatType;

    @ApiModelProperty(value = "状态")
    private String status;

    @ApiModelProperty(value = "绑定人员")
    private String occupant;
}
