// 루틴 구성 운동 기록 한 건을 조회해 상세 정보와 관리 버튼을 표시합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

function ExerciseRoutineItemDetail({itemId}) {
    // 조회한 구성 항목 정보를 저장합니다.
    const [item, setItem] = useState(null);
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true);
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')
    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        axios.get(`/api/exercise-routine-items/${itemId}`, {withCredentials: true}).then((r) => setItem(r.data)).catch((e) => setError(e.response?.status === 404 ? '해당 루틴 구성을 찾을 수 없습니다.' : '루틴 구성을 불러오지 못했습니다.')).finally(() => setLoading(false))
    }, [itemId])
    if (loading) return <p>루틴 구성을 불러오는 중입니다.</p>;
    if (error) return <p>{error}</p>;
    if (!item) return null
    return <section><h1>운동 루틴 구성 상세</h1>
        <dl>
            <dt>번호</dt>
            <dd>{item.routine_item_id}</dd>
            <dt>루틴 번호</dt>
            <dd>{item.routine_id}</dd>
            <dt>운동 번호</dt>
            <dd>{item.exercise_id}</dd>
            <dt>표시 순서</dt>
            <dd>{item.display_order}</dd>
            <dt>목표 세트</dt>
            <dd>{item.target_sets ?? '-'}</dd>
            <dt>목표 반복</dt>
            <dd>{item.target_repetitions ?? '-'}</dd>
            <dt>목표 시간(분)</dt>
            <dd>{item.target_duration_min ?? '-'}</dd>
            <dt>목표 중량(kg)</dt>
            <dd>{item.target_weight_kg ?? '-'}</dd>
        </dl>
        <p><a
            href={`/?page=exercise_routines&section=exercise_routine_items&mode=update&routine_item_id=${itemId}`}>수정</a>{' | '}<a
            href={`/?page=exercise_routines&section=exercise_routine_items&mode=delete&routine_item_id=${itemId}`}>삭제</a>{' | '}<a
            href={`/?page=exercise_routines&section=exercise_routine_items&routine_id=${item.routine_id}`}>목록으로</a></p>
    </section>
}

export default ExerciseRoutineItemDetail
