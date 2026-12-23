package min.boot.healthmate.exercises.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// 운동 종류의 기존 화면 템플릿 경로를 반환하는 화면 Controller입니다.
@Controller
public class ExerciseReactController {

    // 운동 종류 페이지에 연결되는 기존 화면 템플릿 이름을 반환합니다.
    @GetMapping("/ExerciseSelectView")
    public String exerciseSelectView() {
        return "./exercise_diaries/exercises/exercise_axiosreact";
    }
}

