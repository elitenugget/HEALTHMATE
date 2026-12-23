// 운동 종류 목록을 불러와 표시하고 필요한 상세·등록 화면을 연결합니다.
import { CatalogSearch } from '../../foods/FoodList.jsx'
function ExerciseList({ownerId}) {
  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section>
      <h1>운동 종류 목록</h1>
      <p>
        <a href="/?page=exercise_diaries&section=exercises&mode=create">
          운동 종류 등록
        </a>
      </p>
      <CatalogSearch ownerId={ownerId} endpoint="/api/exercises/search" searchLabel="운동명 검색">
        {(exercises) => (
        <table>
          <thead>
            <tr>
              <th>운동 번호</th>
              <th>운동명</th>
              <th>분류</th>
              <th>MET</th>
              <th>기본 운동 시간(분)</th>
              <th>설명</th>
              <th>공개 여부</th>
              <th>생성 시각</th>
              <th>수정 시각</th>
            </tr>
          </thead>
          <tbody>
            {exercises.map((exercise) => (
              <tr key={exercise.exercise_id}>
                <td>
                  <a href={`/?page=exercise_diaries&section=exercises&exercise_id=${exercise.exercise_id}`}>
                    {exercise.exercise_id}
                  </a>
                </td>
                <td>{exercise.exercise_name}</td>
                <td>{exercise.exercise_category}</td>
                <td>{exercise.met_value ?? '-'}</td>
                <td>{exercise.default_duration_min ?? '-'}</td>
                <td>{exercise.description ?? '-'}</td>
                <td>{exercise.is_public ? '공개' : '비공개'}</td>
                <td>{exercise.created_at}</td>
                <td>{exercise.updated_at}</td>
              </tr>
            ))}
          </tbody>
        </table>
        )}
      </CatalogSearch>
    </section>
  )
}

export default ExerciseList
