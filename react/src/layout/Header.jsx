// 공통 메뉴를 만들고 인증된 회원에게 프로필과 AI 상담 위젯을 표시합니다.
import { useRef, useState } from 'react'

// AI 상담 버튼의 열림 상태를 관리하고 FastAPI 상담 화면을 iframe으로 연결합니다.
function ChatWidget() {
  // AI 상담 위젯이 열려 있는지 나타냅니다.
  const [isChatOpen, setIsChatOpen] = useState(false)
  // 최초로 상담을 연 이후에 iframe을 표시할지 결정합니다.
  const [hasOpenedChat, setHasOpenedChat] = useState(false)
  const chatButton = useRef(null)
  // 같은 호스트를 사용해야 Spring Security의 호스트 전용 세션 쿠키를 유지할 수 있습니다.
  const widgetUrl = window.location.hostname === 'localhost'
    ? 'http://localhost:8000/chat-ui'
    : 'http://127.0.0.1:8000/chat-ui'

  // AI 상담 창을 닫은 뒤 상담 버튼에 키보드 초점을 돌려줍니다.
  function closeChat() {
    setIsChatOpen(false)
    chatButton.current?.focus()
  }

  // 위젯의 열림 상태를 바꾸고 처음 열 때 iframe이 생성되도록 합니다.
  function toggleChat() {
    if (isChatOpen) {
      closeChat()
    } else {
      setHasOpenedChat(true)
      setIsChatOpen(true)
    }
  }

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <>
    <button
      ref={chatButton}
      className="ai-chat-toggle"
      type="button"
      aria-expanded={isChatOpen}
      aria-controls="ai-chat-panel"
      onClick={toggleChat}
    >
      <span className="ai-chat-toggle__icon" aria-hidden="true">{isChatOpen ? '×' : 'AI'}</span>
      {isChatOpen ? '채팅 닫기' : 'AI 건강 상담'}
    </button>
    <aside id="ai-chat-panel" className="ai-chat-panel" aria-labelledby="ai-chat-panel-title" hidden={!isChatOpen}>
      <div className="ai-chat-panel__header">
        <strong id="ai-chat-panel-title">AI 건강 상담</strong>
        <button type="button" className="ai-chat-panel__close" aria-label="채팅창 닫기" onClick={closeChat}>×</button>
      </div>
      {hasOpenedChat && (
        <iframe
          className="ai-chat-panel__frame"
          src={widgetUrl}
          title="HEALTHMATE AI 건강 상담 채팅"
          referrerPolicy="no-referrer"
        />
      )}
    </aside>
    </>
  )
}

function Header({ isAuthenticated }) {
  const navigation = [
    { label: '건강 목표', href: '/?page=health_goals' },
    { label: '신체 측정', href: '/?page=body_measurements' },
    { label: '음식', href: '/?page=foods' },
    { label: '식단', href: '/?page=meal_diaries' },
    { label: '수분', href: '/?page=water_intakes' },
    { label: '레시피', href: '/?page=recipes' },
    { label: '운동', href: '/?page=exercise_diaries' },
    { label: '운동 루틴', href: '/?page=exercise_routines' },
  ]

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <>
      <header className="site-header">
        <div className="site-header__top">
          <a className="site-brand" href="/" aria-label="HEALTHMATE 홈">
            <span className="site-brand__mark">H</span>
            <span>
              <strong>HEALTHMATE</strong>
              <small>나의 건강 기록 파트너</small>
            </span>
          </a>
          {isAuthenticated && <a className="profile-link" href="/?page=members">프로필</a>}
        </div>
        <nav className="main-navigation" aria-label="주요 건강 관리">
          {navigation.map((item) => (
            <a key={item.href} href={item.href}>{item.label}</a>
          ))}
        </nav>
      </header>
      {isAuthenticated && <ChatWidget />}
    </>
  )
}

export default Header
