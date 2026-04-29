package top.sjh.week08;

import com.alibaba.fastjson2.JSON;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import top.sjh.week08.entity.Address;
import top.sjh.week08.entity.User;


import java.util.Objects;

@SpringBootTest
@Slf4j
public class RedisServiceTest {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

/**
 * 测试 StringRedisTemplate 模板的基本操作
 */

    /**
     * @Test public void testConnection() throws Exception {
     * // 测试字符串操作
     * stringRedisTemplate. opsForValue().set("hello", "world");
     * stringRedisTemplate. opsForValue().set("code:13900001111", "1234");
     * stringRedisTemplate. opsForValue().set("code:13900002222", "8899");
     * <p>
     * // 取值
     * String value = stringRedisTemplate. opsForValue().get("hello");
     * log.info("Redis 字符串测试结果:{}",value);
     * String code = stringRedisTemplate. opsForValue().get("code:13900001111");
     * log.info("13900001111 验证码测试结果:{}",code);
     * String code2 = stringRedisTemplate. opsForValue().get("code:13900002222");
     * log.info("13900002222 验证码测试结果:{}",code2);
     * }
     */

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 测试 RedisTemplate 模板的基本操作
     */
    @Test
    public void testRedisTemplate() throws Exception {
// 测试字符串操作
        redisTemplate.opsForValue().set("code:13900003333", "0000");
        String code = Objects.requireNonNull(redisTemplate.opsForValue().get("code:13900003333")).toString();
        log.info("13900003333 验证码测试结果:{}", code);

// 测试对象操作
        Address address = new Address();
        address.setCity("南京市");
        address.setStreet("栖霞区羊山北路1号");
        address.setZipCode("210000");

        User user = new User();
        user.setName("张三");
        user.setAge(22);
        user.setEmail("zhangsan@qq.com");
        user.setAddress(address);
        redisTemplate.opsForValue().set("user:001", user);

        Object userObj = redisTemplate.opsForValue().get("user:001");
//反序列化
        User user2 = JSON.parseObject(JSON.toJSONString(userObj), User.class);
        log.info("user:001 测试结果:{}", user2);
    }
}