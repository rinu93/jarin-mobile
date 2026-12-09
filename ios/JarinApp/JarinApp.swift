import SwiftUI
import WebKit
import UIKit

private let jBackground = Color(red: 16 / 255, green: 13 / 255, blue: 11 / 255)
private let jCard = Color(red: 33 / 255, green: 24 / 255, blue: 19 / 255)
private let jCopper = Color(red: 232 / 255, green: 164 / 255, blue: 116 / 255)

enum Destination: String, CaseIterable, Identifiable {
    case member, employee, owner, website

    var id: Self { self }

    var title: String {
        switch self {
        case .member: "Members"
        case .employee: "Employees"
        case .owner: "Owner"
        case .website: "Visit the website"
        }
    }

    var subtitle: String {
        switch self {
        case .member: "Membership, check-ins and progress"
        case .employee: "Staff dashboard and daily operations"
        case .owner: "Owner sign-in and studio administration"
        case .website: "Plans, opening hours and trial bookings"
        }
    }

    var icon: String {
        switch self {
        case .member: "person.crop.circle"
        case .employee: "briefcase"
        case .owner: "building.2"
        case .website: "globe"
        }
    }

    var url: URL {
        switch self {
        case .member: URL(string: "https://jarin-website.vercel.app/member")!
        case .employee, .owner: URL(string: "https://jarin-dashboard.vercel.app/")!
        case .website: URL(string: "https://jarin-website.vercel.app/")!
        }
    }
}

enum NavigationPolicy {
    static func embeds(_ url: URL) -> Bool {
        guard url.scheme?.lowercased() == "https", url.user == nil, url.password == nil,
              url.port == nil || url.port == 443 else { return false }
        return ["jarin-website.vercel.app", "jarin-dashboard.vercel.app"]
            .contains(url.host?.lowercased() ?? "")
    }

    static func opensExternally(_ url: URL) -> Bool {
        guard let scheme = url.scheme?.lowercased() else { return false }
        if scheme == "https" {
            return url.host != nil && url.user == nil && url.password == nil
        }
        return ["tel", "mailto", "geo", "whatsapp"].contains(scheme)
    }
}

@main
struct JarinApp: App {
    var body: some Scene {
        WindowGroup {
            HomeScreen()
                .preferredColorScheme(.dark)
        }
    }
}

struct HomeScreen: View {
    @State private var destination: Destination?
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var brandVisible = false

    var body: some View {
        GeometryReader { geometry in
            ZStack {
                jBackground.ignoresSafeArea()
                Image("JarinHero")
                    .resizable()
                    .scaledToFill()
                    .frame(width: geometry.size.width, height: geometry.size.height)
                    .clipped()
                    .accessibilityHidden(true)

                LinearGradient(stops: [
                    .init(color: jBackground.opacity(0.65), location: 0),
                    .init(color: jBackground.opacity(0.16), location: 0.31),
                    .init(color: jBackground.opacity(0.95), location: 0.76),
                    .init(color: jBackground, location: 1)
                ], startPoint: .top, endPoint: .bottom)
                .accessibilityHidden(true)

                ScrollView {
                    VStack(alignment: .leading, spacing: 0) {
                        brand
                            .opacity(brandVisible || reduceMotion ? 1 : 0)
                            .offset(y: brandVisible || reduceMotion ? 0 : 7)

                        Spacer(minLength: 64)

                        Text("THUCKALAY, TAMIL NADU")
                            .font(.caption.weight(.bold))
                            .tracking(2)
                            .foregroundStyle(jCopper)

                        VStack(alignment: .leading, spacing: -2) {
                            Text("Glow up.")
                            Text("Lift up.").foregroundStyle(jCopper)
                            Text("Level up.")
                        }
                        .font(.system(size: 46, weight: .black))
                        .minimumScaleFactor(0.72)
                        .accessibilityElement(children: .combine)
                        .padding(.top, 8)

                        Menu {
                            ForEach([Destination.member, .employee, .owner]) { item in
                                Button {
                                    destination = item
                                } label: {
                                    Label(item.title, systemImage: item.icon)
                                }
                            }
                        } label: {
                            HStack(spacing: 8) {
                                Text("Log in").fontWeight(.bold)
                                Image(systemName: "chevron.down").font(.caption.weight(.heavy))
                            }
                            .foregroundStyle(jBackground)
                            .frame(maxWidth: .infinity, minHeight: 54)
                            .background(jCopper, in: RoundedRectangle(cornerRadius: 14))
                        }
                        .accessibilityLabel("Log in")
                        .padding(.top, 20)

                        Button {
                            destination = .website
                        } label: {
                            Text("Explore the gym")
                                .fontWeight(.semibold)
                                .foregroundStyle(.white)
                                .frame(maxWidth: .infinity, minHeight: 48)
                                .background(jCard.opacity(0.84), in: RoundedRectangle(cornerRadius: 14))
                                .overlay(RoundedRectangle(cornerRadius: 14)
                                    .strokeBorder(jCopper.opacity(0.24), lineWidth: 1))
                        }
                        .buttonStyle(.plain)
                        .padding(.top, 8)
                    }
                    .padding(.horizontal, 24)
                    .padding(.top, 20)
                    .padding(.bottom, 22)
                    .frame(minHeight: geometry.size.height)
                    .frame(maxWidth: 560)
                    .frame(maxWidth: .infinity)
                }
                .scrollIndicators(.hidden)
            }
        }
        .background(jBackground.ignoresSafeArea())
        .onAppear {
            if reduceMotion { brandVisible = true }
            else { withAnimation(.easeOut(duration: 0.36)) { brandVisible = true } }
        }
        .fullScreenCover(item: $destination) { item in
            PortalScreen(destination: item)
        }
    }

    private var brand: some View {
        HStack(spacing: 9) {
            Image("JarinMark")
                .resizable()
                .frame(width: 58, height: 58)
                .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 1) {
                Text("JARIN")
                    .font(.system(size: 27, weight: .black))
                    .tracking(3)
                    .foregroundStyle(jCopper)
                Text("FITNESS STUDIO")
                    .font(.caption2.weight(.heavy))
                    .tracking(2)
            }
        }
        .accessibilityElement(children: .combine)
    }
}

final class PortalState: ObservableObject {
    @Published var busy = true
    @Published var unavailable = false
    weak var webView: WKWebView?
}

struct PortalScreen: View {
    let destination: Destination
    @StateObject private var portal = PortalState()
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            ZStack {
                PortalView(address: destination.url, state: portal)
                if portal.busy {
                    VStack {
                        ProgressView().tint(jCopper).padding(.top, 7)
                        Spacer()
                    }
                }
                if portal.unavailable {
                    VStack(spacing: 14) {
                        Text("Page unavailable").font(.title2.bold())
                        Text("Check your connection and try again.").foregroundStyle(.secondary)
                        Button("Try again") { portal.webView?.load(URLRequest(url: destination.url)) }
                            .buttonStyle(.borderedProminent).tint(jCopper)
                    }
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .background(jBackground)
                }
            }
            .navigationTitle(destination.title)
            .navigationBarTitleDisplayMode(.inline)
            .toolbarBackground(jBackground, for: .navigationBar)
            .toolbarBackground(.visible, for: .navigationBar)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button("Home") { dismiss() }.tint(jCopper)
                }
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button {
                        let current = portal.webView?.url
                        let valid = current.flatMap { NavigationPolicy.embeds($0) ? $0 : nil }
                        UIApplication.shared.open(valid ?? destination.url)
                    } label: {
                        Text("Browser")
                    }
                    .tint(jCopper)
                }
                ToolbarItem(placement: .bottomBar) {
                    Button {
                        portal.webView?.goBack()
                    } label: {
                        Label("Back", systemImage: "chevron.left")
                    }
                    .tint(jCopper)
                }
                ToolbarItem(placement: .bottomBar) {
                    Button {
                        portal.webView?.reload()
                    } label: {
                        Label("Reload", systemImage: "arrow.clockwise")
                    }
                    .tint(jCopper)
                }
            }
        }
    }
}

struct PortalView: UIViewRepresentable {
    let address: URL
    let state: PortalState

    func makeCoordinator() -> Coordinator { Coordinator(state: state) }

    func makeUIView(context: Context) -> WKWebView {
        let configuration = WKWebViewConfiguration()
        configuration.websiteDataStore = .default()
        configuration.preferences.javaScriptCanOpenWindowsAutomatically = false
        if let script = phoneLayoutScript() {
            configuration.userContentController.addUserScript(
                WKUserScript(source: script, injectionTime: .atDocumentEnd, forMainFrameOnly: true)
            )
        }
        let web = WKWebView(frame: .zero, configuration: configuration)
        web.navigationDelegate = context.coordinator
        web.allowsBackForwardNavigationGestures = true
        state.webView = web
        web.load(URLRequest(url: address))
        return web
    }

    func updateUIView(_ uiView: WKWebView, context: Context) { }

    private func phoneLayoutScript() -> String? {
        guard let scriptURL = Bundle.main.url(forResource: "phone", withExtension: "js", subdirectory: "phone-layout"),
              let cssURL = Bundle.main.url(forResource: "phone", withExtension: "css", subdirectory: "phone-layout"),
              let script = try? String(contentsOf: scriptURL, encoding: .utf8),
              let css = try? String(contentsOf: cssURL, encoding: .utf8),
              let data = try? JSONEncoder().encode(css) else { return nil }
        return "(\(script))(\(String(decoding: data, as: UTF8.self)));"
    }

    final class Coordinator: NSObject, WKNavigationDelegate {
        let state: PortalState

        init(state: PortalState) { self.state = state }

        func webView(_ webView: WKWebView, decidePolicyFor action: WKNavigationAction,
                     decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {
            guard let url = action.request.url else {
                decisionHandler(.cancel)
                return
            }
            if action.targetFrame?.isMainFrame == false {
                decisionHandler(.allow)
                return
            }
            if NavigationPolicy.embeds(url) {
                if action.targetFrame == nil {
                    decisionHandler(.cancel)
                    webView.load(action.request)
                } else {
                    decisionHandler(.allow)
                }
                return
            }
            decisionHandler(.cancel)
            if NavigationPolicy.opensExternally(url) {
                UIApplication.shared.open(url)
            }
        }

        func webView(_ webView: WKWebView, didStartProvisionalNavigation navigation: WKNavigation!) {
            state.busy = true
            state.unavailable = false
        }

        func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
            state.busy = false
        }

        func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!,
                     withError error: Error) {
            fail(error)
        }

        func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) {
            fail(error)
        }

        func webViewWebContentProcessDidTerminate(_ webView: WKWebView) {
            state.busy = false
            state.unavailable = true
        }

        private func fail(_ error: Error) {
            let issue = error as NSError
            if issue.domain == NSURLErrorDomain && issue.code == NSURLErrorCancelled { return }
            state.busy = false
            state.unavailable = true
        }
    }
}
