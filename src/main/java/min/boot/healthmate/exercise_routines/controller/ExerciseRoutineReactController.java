package min.boot.healthmate.exercise_routines.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// 운동 루틴의 기존 화면 템플릿 경로를 반환하는 화면 Controller입니다.
@Controller
public class ExerciseRoutineReactController {
    // 운동 루틴 페이지에 연결되는 기존 화면 템플릿 이름을 반환합니다.
    @GetMapping("/ExerciseRoutineSelectView")
    public String exerciseRoutineSelectView() {
        return "./exercise_routines/exercise_routine_axiosreact";
    }
}

