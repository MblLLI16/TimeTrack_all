using Interop.UIAutomationClient;
using System.Runtime.InteropServices;
using TimeTracker.Tools;

namespace TimeTracker.Domain.EventSource
{
    public class WindowHooks : IDisposable
    {
        private List<nint> eventHooks = new List<nint>();

        public event Action<string, string, string> OnOpenWindow;

        delegate void WinEventDelegate(nint hWinEventHook, uint eventType, nint hwnd, int idObject, int idChild, uint dwEventThread, uint dwmsEventTime);

        [DllImport("user32.dll")]
        static extern nint SetWinEventHook(uint eventMin, uint eventMax, nint hmodWinEventProc, WinEventDelegate lpfnWinEventProc, uint idProcess, uint idThread, uint dwFlags);

        [DllImport("user32.dll")]
        static extern nint UnhookWinEvent(nint hWinEventHook);

        private const uint EVENT_SET_FOCUS = 0x8005;

        IAddressExtractor chromeAddresExtractor = new ChromeAddressExtractor();

        private WinEventDelegate GetDelegate(Action<string, string, string?> action)
        {
            void WinEventProc(nint hWinEventHook, uint eventType, nint hwnd, int idObject, int idChild, uint dwEventThread, uint dwmsEventTime)
            {
                var fw = WinApiWindowUtils.GetForegroundWindow();

                if (fw != hwnd || fw == 0)
                {
                    return;
                }

                var procesName = WinApiWindowUtils.GetProcessName(hwnd);

                var title = WinApiWindowUtils.GetWindowTitle(hwnd);

                string? url = null;

                if (procesName != null)
                {
                    if (procesName.Contains("Chrome"))
                    {
                        url = chromeAddresExtractor.GetAddress(hwnd);
                    }

                    action?.Invoke(procesName!, title, url);
                }

            }

            return WinEventProc;
        }

        private const uint WINEVENT_OUTOFCONTEXT = 0;
        private const uint EVENT_OBJECT_VALUECHANGE = 0x800E;

        public void Subscribe()
        {
            var dele = GetDelegate(OnOpenWindow!);
            //IntPtr m_hhook = SetWinEventHook(EVENT_SYSTEM_FOREGROUND, EVENT_SYSTEM_FOREGROUND, IntPtr.Zero, dele, 0, 0, WINEVENT_OUTOFCONTEXT);

            eventHooks.Add(SetWinEventHook(EVENT_SET_FOCUS, EVENT_SET_FOCUS, nint.Zero, dele, 0, 0, WINEVENT_OUTOFCONTEXT));
            //eventHooks.Add(SetWinEventHook(EVENT_OBJECT_VALUECHANGE, EVENT_OBJECT_VALUECHANGE, nint.Zero, dele, 0, 0, WINEVENT_OUTOFCONTEXT));
            //eventHooks.Add(SetWinEventHook(3, 3, IntPtr.Zero, dele, 0, 0, WINEVENT_OUTOFCONTEXT));

            eventHooks.Add(SetWinEventHook(0x800C, 0x800C, nint.Zero, dele, 0, 0, WINEVENT_OUTOFCONTEXT));
        }

        public void Dispose()
        {
            foreach (var eventHookId in eventHooks)
            {
                UnhookWinEvent(eventHookId);
            }
        }
    }

    public interface IAddressExtractor
    {
        string GetAddress(nint hwnd);
    }

    public class ChromeAddressExtractor : IAddressExtractor
    {
        CUIAutomation automation = new CUIAutomation();

        public string GetAddress(nint hwnd)
        {
            var element = automation.ElementFromHandle(hwnd);

            var condEditable = automation.CreatePropertyCondition(30003, 50004);

            var conditionPanel = automation.CreatePropertyCondition(30003, 0xC371);

            var all = element.FindAll(TreeScope.TreeScope_Children, conditionPanel);

            if (all is not null && all.Length > 1)
            {
                var second = all.GetElement(all.Length - 1);

                var searchBar = second.FindFirst(TreeScope.TreeScope_Descendants, condEditable);

                if (searchBar != null)
                {
                    var pattern = searchBar.GetCurrentPattern(10002) as IUIAutomationValuePattern;
                    var value = pattern!.CurrentValue;
                    return value;
                }
            }

            return null;
        }

    }
}
