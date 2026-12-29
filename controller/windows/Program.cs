// SPDX-FileCopyrightText: 2026 ybblab
// SPDX-License-Identifier: Apache-2.0

using System;
using System.IO;
using System.Threading;
using System.Windows.Forms;

namespace DDRemote;

static class Program
{
    // A fatal runtime exit can skip exception handlers. Persist the last startup step before entering it.
    // Only fixed stage names and HRESULTs belong here. Never write URLs, paths or exception text.
    static string? startupFile;
    static string startupStep = "data";
    internal static void StartupStage(string stage)
    {
        startupStep = stage;
        if (startupFile == null) return;
        try
        {
            File.WriteAllText(startupFile, stage);
        }
        catch (Exception ex) when (ex is IOException or UnauthorizedAccessException or ArgumentException or NotSupportedException) { }
        if (stage == "ready") startupFile = null;
    }

    internal static void StartupFailure(Exception error) => StartupStage($"{startupStep}_failed 0x{error.HResult:X8}");

    [STAThread]
    static void Main()
    {
        // One window per user: a second launch brings the first one forward. Two would fight over the core's state.
        using var single = new Mutex(true, @"Local\DDRemote.Controller", out var first);
        if (!first)
        {
            Native.PostMessage(Native.HWND_BROADCAST, MainForm.ShowMessage, IntPtr.Zero, IntPtr.Zero);
            return;
        }
        var rawEnvDir = Environment.GetEnvironmentVariable("DDREMOTE_DATA_DIR");
        var dataDir = rawEnvDir?.Trim().Trim('"');
        if (string.IsNullOrWhiteSpace(dataDir))
        {
            var localAppData = Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData);
            if (string.IsNullOrWhiteSpace(localAppData))
            {
                var strings = Strings.For(null);
                MessageBox.Show($"{strings.InvalidDataDirectory}\n\n%LOCALAPPDATA%", strings.AppName, MessageBoxButtons.OK, MessageBoxIcon.Error);
                return;
            }
            dataDir = Path.Combine(localAppData, "DDRemote");
        }
        if (!Path.IsPathFullyQualified(dataDir) || dataDir.StartsWith(@"\\", StringComparison.Ordinal))
        {
            var strings = Strings.For(null);
            MessageBox.Show($"{strings.InvalidDataDirectory}\n\n{dataDir}", strings.AppName, MessageBoxButtons.OK, MessageBoxIcon.Error);
            return;
        }
        MainForm window;
        try
        {
            Directory.CreateDirectory(dataDir);
            startupFile = Path.Combine(dataDir, "startup.log");
            StartupStage("winforms");
            ApplicationConfiguration.Initialize();
            StartupStage("window");
            window = new MainForm(dataDir);
        }
        catch (Exception ex)
        {
            StartupFailure(ex);
            var strings = Strings.For(null);
            MessageBox.Show($"{strings.StartupFailed}\n\n{startupStep}",
                strings.AppName, MessageBoxButtons.OK, MessageBoxIcon.Error);
            Environment.ExitCode = 1;
            return;
        }
        StartupStage("show");
        Application.Run(window);
    }
}
