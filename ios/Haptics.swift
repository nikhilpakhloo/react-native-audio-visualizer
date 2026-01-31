import NitroModules

class Haptics: HybridHapticsSpec {
  func impact(style: ImpactFeedbackStyle) throws {
    let generator: UIImpactFeedbackGenerator
    switch style {
    case .light: generator = UIImpactFeedbackGenerator(style: .light)
    case .medium: generator = UIImpactFeedbackGenerator(style: .medium)
    case .heavy: generator = UIImpactFeedbackGenerator(style: .heavy)
    case .soft: generator = UIImpactFeedbackGenerator(style: .soft)
    case .rigid: generator = UIImpactFeedbackGenerator(style: .rigid)
    }
    generator.impactOccurred()
  }

  func notification(type: NotificationFeedbackType) throws {
    let generator = UINotificationFeedbackGenerator()
    switch type {
    case .success: generator.notificationOccurred(.success)
    case .warning: generator.notificationOccurred(.warning)
    case .error: generator.notificationOccurred(.error)
    }
  }

  func selection() throws {
    let generator = UISelectionFeedbackGenerator()
    generator.selectionChanged()
  }
}
