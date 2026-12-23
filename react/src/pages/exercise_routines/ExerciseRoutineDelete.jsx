// 운동 루틴 삭제 대상과 확인 화면을 표시하고 삭제 성공 후 연결된 화면으로 돌아갑니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

function ExerciseRoutineDelete({routineId}) {
    // 조회한 운동 루틴 정보를 저장합니다.
    const [routine, setRoutine] = useState(null);
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true);
    // 삭제 요청 중에는 중복 클릭을 막는 상태입니다.
    const [deleting, setDeleting] = useState(false);
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')
    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        axios.get(`/api/exercise-routines/${routineId}`, {withCredentials: true}).then((r) => setRoutine(r.data)).catch(() => setError('운동 루틴을 찾을 수 없습니다.')).finally(() => setLoading(false))
    }, [routineId])
    // 선택된 기록의 삭제 요청을 처리하고 연결 화면으로 복귀합니다.
    const remove = async () => {
        if (!window.confirm('루틴과 구성 운동을 삭제하시겠습니까?')) return;
        setDeleting(true);
        setError('');
        try {
            await axios.delete(`/api/exercise-routines/${routineId}`, {withCredentials: true});
            window.location.href = '/?page=exercise_routines'
        } catch (x) {
            setError(x.response?.status === 404 ? '운동 루틴을 찾을 수 없습니다.' : '삭제 중 오류가 발생했습니다.')
        } finally {
            setDeleting(false)
        }
    }
    if (loading) return <p>운동 루틴을 불러오는 중입니다.</p>;
    if (!routine) return <p>{error}</p>
    return <section><h1>운동 루틴 삭제</h1>{error && <p>{error}</p>}<p>{routine.routine_name} 루틴과 구성 운동을 삭제하시겠습니까?</p>
        <button type="button" onClick={remove} disabled={deleting}>{deleting ? '삭제 중...' : '삭제'}</button>
        {' '}<a href={`/?page=exercise_routines&routine_id=${routineId}`}>취소</a></section>
}

export default ExerciseRoutineDelete
