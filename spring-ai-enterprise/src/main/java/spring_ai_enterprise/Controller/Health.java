package spring_ai_enterprise.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class Health {

    @GetMapping
    public String greeting(){
        return "Hello Server is Working fine ";
    }
}
