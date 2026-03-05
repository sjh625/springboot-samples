package top.sjh.hello.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.sjh.hello.vo.ResultVO;

/**
 * Hello接口控制器
 */
@RestController
@RequestMapping("/api")
public class HelloController {

    /**
     * Hello接口
     * @return 统一格式的欢迎信息
     */
    @GetMapping("/hello")
    public ResultVO<String> hello() {
        return ResultVO.success("Hello Spring Boot222");
    }
}