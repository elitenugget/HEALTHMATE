package min.boot.healthmate.exercise_routine_items.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// 루틴 구성 운동의 기존 화면 템플릿 경로를 반환하는 화면 Controller입니다.
@Controller
public class ExerciseRoutineItemReactController {

    // 루틴 구성 운동 페이지에 연결되는 기존 화면 템플릿 이름을 반환합니다.
    @GetMapping("/ExerciseRoutineItemSelectView")
    public String exerciseRoutineItemSelectView() {
        return "./exercise_routines/exercise_routine_items/exercise_routine_item_axiosreact";
    }
}

