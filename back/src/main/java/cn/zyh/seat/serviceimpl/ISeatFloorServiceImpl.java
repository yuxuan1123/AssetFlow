package cn.zyh.seat.serviceimpl;

import cn.zyh.seat.entity.SeatFloor;
import cn.zyh.seat.mapper.SeatFloorMapper;
import cn.zyh.seat.service.ISeatFloorService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 座位楼层接口实现
 * @author 张宇恒
 */
@Slf4j
@Service
@Transactional
public class ISeatFloorServiceImpl extends ServiceImpl<SeatFloorMapper, SeatFloor> implements ISeatFloorService {
}
