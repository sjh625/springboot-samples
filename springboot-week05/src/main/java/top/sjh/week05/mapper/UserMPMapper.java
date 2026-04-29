package top.sjh.week05.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import top.sjh.week05.entity.User;
/**
 * @author sjh
 * @date 2026/4/2
 * @description UserMPMapper: 空接⼝：BaseMapper 已封装所有单表 CRUD ⽅法，⽆需
⼿动编写
 **/
@Mapper
public interface UserMPMapper extends BaseMapper<User> {
}
