package cn.zyh.seat.serviceimpl;

import cn.zyh.seat.entity.SeatArea;
import cn.zyh.seat.mapper.SeatAreaMapper;
import cn.zyh.seat.service.ISeatAreaService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 座位功能区接口实现
 * @author 张宇恒
 */
@Slf4j
@Service
@Transactional
public class ISeatAreaServiceImpl extends ServiceImpl<SeatAreaMapper, SeatArea> implements ISeatAreaService {
}
