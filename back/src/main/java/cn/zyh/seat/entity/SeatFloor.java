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
 * 座位楼层
 * @author 张宇恒
 */
@Data
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "a_seat_floor")
@TableName("a_seat_floor")
@ApiModel(value = "座位楼层")
public class SeatFloor extends ZyhBaseEntity {

    private static final long serialVersionUID = 1L;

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

    @ApiModelProperty(value = "排序")
    private Integer sortIndex;
}
