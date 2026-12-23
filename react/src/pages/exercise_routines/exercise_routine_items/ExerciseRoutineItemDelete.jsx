// 루틴 구성 운동 삭제 대상과 확인 화면을 표시하고 삭제 성공 후 연결된 화면으로 돌아갑니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

function ExerciseRoutineItemDelete({itemId}) {
    // 조회한 구성 항목 정보를 저장합니다.
    const [item, setItem] = useState(null);
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true);
    // 삭제 요청 중에는 중복 클릭을 막는 상태입니다.
    const [deleting, setDeleting] = useState(false);
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')
    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        axios.get(`/api/exercise-routine-items/${itemId}`, {withCredentials: true}).then((r) => setItem(r.data)).catch(() => setError('루틴 구성을 찾을 수 없습니다.')).finally(() => setLoading(false))
    }, [itemId])
    // 선택된 기록의 삭제 요청을 처리하고 연결 화면으로 복귀합니다.
    const remove = async () => {
        if (!window.confirm('이 루틴 운동을 삭제하시겠습니까?')) return;
        setDeleting(true);
        setError('');
        try {
            await axios.delete(`/api/exercise-routine-items/${itemId}`, {withCredentials: true});
            window.location.href = `/?page=exercise_routines&routine_id=${item.routine_id}`
        } catch (x) {
            setError(x.response?.status === 404 ? '루틴 구성을 찾을 수 없습니다.' : '삭제 중 오류가 발생했습니다.')
        } finally {
            setDeleting(false)
        }
    }
    if (loading) return <p>루틴 구성을 불러오는 중입니다.</p>;
    if (!item) return <p>{error}</p>
    return <section><h1>루틴 운동 삭제</h1>{error && <p>{error}</p>}<p>{item.display_order}번째 루틴 운동을 삭제하시겠습니까?</p>
        <button type="button" onClick={remove} disabled={deleting}>{deleting ? '삭제 중...' : '삭제'}</button>
        {' '}<a href={`/?page=exercise_routines&routine_id=${item.routine_id}`}>취소</a>
    </section>
}

export default ExerciseRoutineItemDelete
