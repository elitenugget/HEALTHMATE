package min.boot.healthmate.exercise_set_records.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// 운동 세트 기록의 기존 화면 템플릿 경로를 반환하는 화면 Controller입니다.
@Controller
public class ExerciseSetRecordReactController {

    // 운동 세트 기록 페이지에 연결되는 기존 화면 템플릿 이름을 반환합니다.
    @GetMapping("/ExerciseSetRecordSelectView")
    public String exerciseSetRecordSelectView() {
        return "./exercise_diaries/exercise_set_records/exercise_set_record_axiosreact";
    }
}

