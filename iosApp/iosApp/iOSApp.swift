import SwiftUI
import Shared
import URLImage

@main
struct RickAndMortyApp: App {
    let store: ObservableCharacterStore

    init() {
        KoinHelperKt.doInitKoin()
        let helper = KoinHelper()
        store = ObservableCharacterStore(store: helper.characterStore)
    }

    var body: some Scene {
        WindowGroup {
            RootCharacterView()
                .environmentObject(store)
        }
    }
}

class ObservableCharacterStore: ObservableObject {
    @Published var state: CharacterState = CharacterState(loading: false, characters: [])
    @Published var sideEffect: CharacterEffect?

    let store: CharacterStore
    private var stateWatcher: Closeable?
    private var sideEffectWatcher: Closeable?

    init(store: CharacterStore) {
        self.store = store

        stateWatcher = store.watchState().watch { [weak self] state in
            self?.state = state
        }

        sideEffectWatcher = store.watchSideEffect().watch { [weak self] effect in
            self?.sideEffect = effect
        }
        store.dispatch(action: CharacterAction.Load(force: false))
    }

    func dispatch(_ action: CharacterAction) {
        store.dispatch(action: action)
    }

    deinit {
        stateWatcher?.close()
        sideEffectWatcher?.close()
    }
}

struct RootCharacterView: View {
    @EnvironmentObject var store: ObservableCharacterStore

    var body: some View {
        ZStack {
            NavigationView {
                CharacterListView()
            }
            .navigationViewStyle(StackNavigationViewStyle())
        }
    }
}

struct CharacterListView: ConnectedCharacterView {

    struct Props {
        let loading: Bool
        let characters: [Character]
        let onReload: () -> Void
    }

    func map(state: CharacterState, dispatch: @escaping (CharacterAction) -> Void) -> Props {
        return Props(
            loading: state.loading,
            characters: state.characters,
            onReload: { dispatch(CharacterAction.Load(force: true)) }
        )
    }

    func body(props: Props) -> some View {
        VStack {
            if props.loading && props.characters.isEmpty {
                ProgressView("Loading...").padding()
            } else {
                List(props.characters, id: \.id) { character in
                    CharacterRow(character: character)
                }
                .refreshable {
                    props.onReload()
                }
            }
        }
        .navigationTitle("Rick & Morty")
    }
}

struct CharacterRow: View {
    let character: Character

    var body: some View {
        HStack(spacing: 16) {
            if let url = URL(string: character.image) {
                URLImage(url) { image in
                    image.resizable()
                        .aspectRatio(contentMode: .fill)
                }
                .frame(width: 60, height: 60)
                .clipShape(Circle())
            }

            VStack(alignment: .leading, spacing: 5) {
                Text(character.name).font(.headline)
                Text("\(character.species), \(character.gender)").font(.subheadline).foregroundColor(.gray)
                Text(character.status).font(.caption).foregroundColor(character.statusColor)
            }
        }
        .padding(.vertical, 5)
    }
}

extension Character {
    var statusColor: Color {
        switch status.lowercased() {
        case "alive": return .green
        case "dead": return .red
        default: return .gray
        }
    }
}

import SwiftUI
import Shared

protocol ConnectedCharacterView: View {
    associatedtype Props
    associatedtype V: View

    func map(state: CharacterState, dispatch: @escaping (CharacterAction) -> Void) -> Props
    func body(props: Props) -> V
}

extension ConnectedCharacterView {
    func render(state: CharacterState, dispatch: @escaping (CharacterAction) -> Void) -> V {
        let props = map(state: state, dispatch: dispatch)
        return body(props: props)
    }

    var body: StoreConnector<CharacterAction, V> {
        StoreConnector(content: render)
    }
}

struct StoreConnector<A, V: View>: View {
    @EnvironmentObject var store: ObservableCharacterStore
    let content: (CharacterState, @escaping (A) -> Void) -> V

    var body: V {
        content(store.state) { action in
            store.dispatch(action as! CharacterAction)
        }
    }
}


