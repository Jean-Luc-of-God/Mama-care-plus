classDiagram
 class App {
 +currentScreen: Screen
 +viewModel: UserViewModel
 }
 class Screen {
 <<enumeration>>
 Welcome, Home, Chat, Risk, Visits, Account, etc.
 }
 class UserViewModel {
 +user: User
 +updateUser(User)
 }
 class User {
 +name: String
 +pregnancyWeek: Int
 +healthScore: Int
 }
 class ChatScreen {
 +messages: List
 +generateAIResponse()`n }
 class VisitsScreen {
 +onFullTranscribe()
 }
 class RiskScreen {
 +evaluateRisk()
 }
 class HomeScreen {
 +DisplayDashboard()
 }
 class AccountScreen {
 +onLogout()
 }
 class DraggableAIButton {
 +onClick()
 }
 class MamaNavbar {
 +onScreenSelected()
 }
 class ChatMessage {
 +text: String
 }
 App --> UserViewModel
 UserViewModel --> User
 App *-- DraggableAIButton
 App *-- MamaNavbar
 App ..> HomeScreen
 App ..> ChatScreen
 App ..> VisitsScreen
 App ..> RiskScreen
 ChatScreen *-- ChatMessage
