// 기존 HEALTHMATE 서버 API에 요청을 보내는 Axios 함수 모음입니다.
import axios from 'axios'

// 운동 루틴 번호에 해당하는 구성 운동 목록을 요청합니다.
export async function getExerciseRoutineItems(routineId, signal) {
    const {data} = await axios.get(`/api/exercise-routine-items/by-routine/${routineId}`, {
        withCredentials: true,
        signal,
    })
    return data
}
