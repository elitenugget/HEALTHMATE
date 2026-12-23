// 운동 기록 목록을 불러와 표시하고 필요한 상세·등록 화면을 연결합니다.
import { useEffect, useState } from 'react'
import { getExercises, getExerciseDiaries } from '../../api/exerciseDiaryApi.js'
import { getSetsByDiary } from '../../api/exerciseSetRecordApi.js'
import { ExerciseSets } from './ExerciseDiaryDetail.jsx'

function ExerciseDiaryList({ownerId}) {
  // 현재 주소의 쿼리 문자열에서 화면 모드나 조회할 기록 번호를 읽습니다.
  const params = new URLSearchParams(window.location.search)
  const memberId = String(ownerId)
  // 현재 선택한 조회 날짜입니다.
  const [date, setDate] = useState(() => params.get('exercise_date') || new Date().toLocaleDateString('sv-SE'))
  // 현재 조회 조건에 대한 조회 결과를 저장합니다.
  const [result, setResult] = useState(null)
  const validMember = /^[1-9][0-9]*$/.test(memberId)

  // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
  useEffect(() => {
    if (!validMember || !date) return
    // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
    const request = new AbortController()

    // 선택한 조회 조건의 데이터를 가져와 상태를 갱신합니다.
    async function load() {
      try {
        const { data: diaries } =
          await getExerciseDiaries(memberId, date, request.signal)
        const [records, exercises] = await Promise.all([
          Promise.all(diaries.map(async (diary) => {
            try {
              const { data: sets } = await getSetsByDiary(diary.exercise_diary_id, request.signal)
              return { ...diary, sets }
            } catch {
              return { ...diary, sets: null }
            }
          })),
          diaries.length ? getExercises(request.signal).then(({ data }) => data).catch(() => []) : [],
        ])
        if (!request.signal.aborted) setResult({ records, exercises })
      } catch (error) {
        if (!request.signal.aborted) {
          const message = error.response?.status === 404
            ? '회원을 찾을 수 없습니다.'
            : '운동 기록을 불러오지 못했습니다.'
          setResult({ message })
        }
      }
    }

    load()
    return () => request.abort()
  }, [memberId, date, validMember])

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section>
      <h1>운동 일지</h1>
      <p><a href="/?page=exercise_diaries&mode=create">운동 기록 등록</a> <a href="/?page=exercise_diaries&section=exercises">운동 종류 보기</a></p>
      <div className="food-toolbar">
        
        <label>기록 날짜
          <input name="exercise_date" type="date" value={date}
            onChange={(event) => { setResult(null); setDate(event.target.value) }} />
        </label>
        <button type="button" onClick={() => {
          const today = new Date().toLocaleDateString('sv-SE')
          if (date !== today) {
            setResult(null)
            setDate(today)
          }
        }}>오늘</button>
      </div>
      {(!validMember || !date) && <p>조회 날짜를 확인해 주세요.</p>}
      {validMember && date && !result && <p role="status">기록을 불러오는 중입니다.</p>}
      {result?.message && <p role="alert">{result.message}</p>}
      {result?.records?.length === 0 && <p>선택한 날짜에 운동 기록이 없습니다.</p>}
      <div className="food-card-grid">
        {result?.records?.map((record) => (
          <article className="food-card" key={record.exercise_diary_id}>
            <h2>{result.exercises.find((exercise) => exercise.exercise_id === record.exercise_id)?.exercise_name ?? '운동명 확인 불가'}</h2>
            <p>{record.start_time?.slice(11, 16) || '시각 미입력'} · {record.duration_min}분</p>
            <ExerciseSets sets={record.sets} />
            <a href={'/?page=exercise_diaries&section=exercise_set_records&mode=create&exercise_diary_id=' + record.exercise_diary_id}>+ 세트 추가</a>
            <div className="food-card__meta">
              <a href={'/?page=exercise_diaries&exercise_diary_id=' + record.exercise_diary_id}>상세보기</a>
              <a href={'/?page=exercise_diaries&mode=update&exercise_diary_id=' + record.exercise_diary_id}>수정</a>
              <a href={'/?page=exercise_diaries&mode=delete&exercise_diary_id=' + record.exercise_diary_id}>삭제</a>
            </div>
          </article>
        ))}
      </div>
    </section>
  )
}

export default ExerciseDiaryList
