using System.Runtime.InteropServices;
using System.Text;

namespace TimeTracker.Tools
{
    internal struct WINDOWINFO
    {
        public uint ownerpid;
        public uint childpid;
    }

    public class WinApiWindowUtils
    {
        #region User32
        [DllImport("user32.dll", SetLastError = true)]
        public static extern uint GetWindowThreadProcessId(IntPtr hWnd, out IntPtr lpdwProcessId);

        /// <summary>
        /// Delegate for the EnumChildWindows method
        /// </summary>
        /// <param name="hWnd">Window handle</param>
        /// <param name="parameter">Caller-defined variable; we use it for a pointer to our list</param>
        /// <returns>True to continue enumerating, false to bail.</returns>
        private delegate bool EnumWindowProc(nint hWnd, nint parameter);

        [DllImport("user32", SetLastError = true)]
        [return: MarshalAs(UnmanagedType.Bool)]
        private static extern bool EnumChildWindows(nint hWndParent, EnumWindowProc lpEnumFunc, nint lParam);
        #endregion

        #region Kernel32
        private const uint PROCESS_QUERY_INFORMATION = 0x400;
        private const uint PROCESS_VM_READ = 0x010;

        [DllImport("kernel32.dll", SetLastError = true)]
        private static extern bool QueryFullProcessImageName([In] nint hProcess, [In] int dwFlags, [Out] StringBuilder lpExeName, ref int lpdwSize);

        [DllImport("kernel32.dll", SetLastError = true)]
        private static extern nint OpenProcess(
            uint dwDesiredAccess,
            [MarshalAs(UnmanagedType.Bool)]
            bool bInheritHandle,
            int dwProcessId
        );
        #endregion

        [DllImport("user32.dll", CharSet = CharSet.Unicode)]
        public static extern nint FindWindowEx(IntPtr parentHandle, IntPtr childAfter, string lclassName);

        [DllImport("user32.dll")]
        public static extern int FindWindow(string text, string class_name);

        [DllImport("user32.dll", CharSet = CharSet.Auto, SetLastError = true)]
        private static extern int GetWindowText(nint hWnd, StringBuilder lpString, int nMaxCount);

        [DllImport("user32.dll", SetLastError = true, CharSet = CharSet.Auto)]
        private static extern int GetWindowTextLength(nint hWnd);

        [DllImport("user32.dll")]
        public static extern nint GetForegroundWindow();

        // Import necessary functions from user32.dll
        [DllImport("user32.dll", SetLastError = true)]
        private static extern IntPtr FindWindowEx(IntPtr parentHandle, IntPtr childAfter, string className, string windowTitle);

        public static List<IntPtr> GetAllWindowsFromProcessID(IntPtr processID, IntPtr window)
        {
            List<IntPtr> hWnds = new List<IntPtr>();

            // Find all hWnds (hWnds) associated with a process id (processID)
            IntPtr hCurWnd = IntPtr.Zero;
            do
            {
                hCurWnd = FindWindowEx(window, hCurWnd, null, null);
                if (hCurWnd == IntPtr.Zero)
                    break;

                IntPtr dwProcID;

                GetWindowThreadProcessId(hCurWnd, out dwProcID);
                if (dwProcID == processID)
                {
                    hWnds.Add(hCurWnd);  // Add the found hCurWnd to the list
                    Console.WriteLine($"Found hWnd {hCurWnd}");
                }
            }
            while (hCurWnd != IntPtr.Zero);

            return hWnds;
        }
        public static List<IntPtr> GetAllWindowsFromProcessID(IntPtr processID)
        {
            List<IntPtr> hWnds = new List<IntPtr>();

            // Find all hWnds (hWnds) associated with a process id (processID)
            IntPtr hCurWnd = IntPtr.Zero;
            do
            {
                hCurWnd = FindWindowEx(IntPtr.Zero, hCurWnd, null, null);
                if (hCurWnd == IntPtr.Zero)
                    break;

                IntPtr dwProcID;

                GetWindowThreadProcessId(hCurWnd, out dwProcID);

                if (dwProcID == processID)
                {
                    hWnds.Add(hCurWnd);  // Add the found hCurWnd to the list

                    foreach (var item in GetAllWindowsFromProcessID(processID, hCurWnd))
                    {
                        hWnds.Add(item);
                    }

                    Console.WriteLine($"Found hWnd {hCurWnd}");
                }
            }
            while (hCurWnd != IntPtr.Zero);

            return hWnds;
        }
        public static string GetWindowTitle(nint hWnd)
        {

            var length = GetWindowTextLength(hWnd) + 1;
            var title = new StringBuilder(length);
            GetWindowText(hWnd, title, length);

            if (hWnd != 0)
            {
                var test = FindWindowEx(hWnd, 0, "Chrome_WidgetWin_1");
            }

            return title.ToString();

        }

        public static string GetProcessName(nint hWnd)
        {
            if (!TryGetPid(hWnd, out var proc))
                return null;

            int capacity = 2000;

            StringBuilder sb = new StringBuilder(capacity);

            QueryFullProcessImageName(proc, 0, sb, ref capacity);

            var processName = sb.ToString(0, capacity);

            return processName;
        }

        public static bool TryGetPid(nint hWnd, out nint proc)
        {
            proc = 0;

            if (hWnd == nint.Zero)
                return false;


            GetWindowThreadProcessId(hWnd, out var pID);

            if ((proc = OpenProcess(PROCESS_QUERY_INFORMATION | PROCESS_VM_READ, false, (int)pID)) == nint.Zero)
                return false;

            return true;
        }
    }
}
