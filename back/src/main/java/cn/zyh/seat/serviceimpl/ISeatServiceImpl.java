package cn.zyh.seat.serviceimpl;

import cn.zyh.seat.entity.Seat;
import cn.zyh.seat.mapper.SeatMapper;
import cn.zyh.seat.service.ISeatService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 座位接口实现
 * @author 郑为中
 */
@Slf4j
@Service
@Transactional
public class ISeatServiceImpl extends ServiceImpl<SeatMapper, Seat> implements ISeatService {
}
