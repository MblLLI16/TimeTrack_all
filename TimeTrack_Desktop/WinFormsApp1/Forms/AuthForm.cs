using System.Diagnostics;
using System.Drawing;
using System.Windows.Forms;
using Microsoft.Extensions.Logging;
using TimeTracker.Domain;

namespace TimeTracker.Forms
{
    public class AuthForm : Form
    {
        private Panel mainPanel;
        private Label titleLabel;
        private Label statusLabel;
        private Button authButton;
        private Button retryButton;
        private PictureBox logoBox;
        private PictureBox loadingSpinner;
        private System.Windows.Forms.Timer authCheckTimer;
        private readonly AccessTokenManager _tokenManager;
        private readonly ILogger<AuthForm> _logger;

        public AuthForm(AccessTokenManager tokenManager, ILogger<AuthForm> logger)
        {
            _tokenManager = tokenManager;
            _logger = logger;
            InitializeComponents();
            SetupStyles();
        }

        private void InitializeComponents()
        {
            // Настройка формы
            this.Size = new Size(400, 500);
            this.StartPosition = FormStartPosition.CenterScreen;
            this.FormBorderStyle = FormBorderStyle.FixedDialog;
            this.MaximizeBox = false;
            this.Text = "TimeTracker - Авторизация";

            // Основная панель
            mainPanel = new Panel
            {
                Dock = DockStyle.Fill,
                Padding = new Padding(20)
            };

            // Логотип (временно используем стандартную иконку, позже заменим на логотип)
            logoBox = new PictureBox
            {
                Size = new Size(200, 200),
                SizeMode = PictureBoxSizeMode.Zoom,
                Image = SystemIcons.Application.ToBitmap(),
                Location = new Point(100, 20)
            };

            // Спиннер загрузки
            loadingSpinner = new PictureBox
            {
                Size = new Size(32, 32),
                SizeMode = PictureBoxSizeMode.Zoom,
                Location = new Point(184, 320),
                Visible = false
            };

            // Заголовок
            titleLabel = new Label
            {
                Text = "TimeTracker",
                Font = new Font("Segoe UI", 24, FontStyle.Bold),
                TextAlign = ContentAlignment.MiddleCenter,
                Location = new Point(0, 240),
                Size = new Size(400, 40)
            };

            // Статус
            statusLabel = new Label
            {
                Text = "Для начала работы необходимо авторизоваться",
                Font = new Font("Segoe UI", 12),
                TextAlign = ContentAlignment.MiddleCenter,
                Location = new Point(20, 290),
                Size = new Size(360, 60)
            };

            // Кнопка авторизации
            authButton = new Button
            {
                Text = "Авторизоваться",
                Font = new Font("Segoe UI", 12),
                Size = new Size(200, 40),
                Location = new Point(100, 370),
                FlatStyle = FlatStyle.Flat
            };
            authButton.Click += OnAuthButtonClick;

            // Кнопка повторной попытки
            retryButton = new Button
            {
                Text = "Повторить попытку",
                Font = new Font("Segoe UI", 12),
                Size = new Size(200, 40),
                Location = new Point(100, 370),
                FlatStyle = FlatStyle.Flat,
                Visible = false
            };
            retryButton.Click += OnRetryButtonClick;

            // Добавление элементов
            mainPanel.Controls.AddRange(new Control[] { 
                logoBox, titleLabel, statusLabel, authButton, retryButton, loadingSpinner 
            });
            this.Controls.Add(mainPanel);

            // Таймер для проверки авторизации
            authCheckTimer = new System.Windows.Forms.Timer
            {
                Interval = 1000
            };
            authCheckTimer.Tick += CheckAuthStatus;
        }

        private void SetupStyles()
        {
            // Современные цвета и стили
            this.BackColor = Color.White;
            mainPanel.BackColor = Color.White;

            // Стили кнопок
            Color primaryColor = Color.FromArgb(0, 120, 212);
            
            authButton.BackColor = primaryColor;
            authButton.ForeColor = Color.White;
            authButton.FlatAppearance.BorderSize = 0;
            authButton.Cursor = Cursors.Hand;

            retryButton.BackColor = primaryColor;
            retryButton.ForeColor = Color.White;
            retryButton.FlatAppearance.BorderSize = 0;
            retryButton.Cursor = Cursors.Hand;

            // Эффекты при наведении
            authButton.MouseEnter += (s, e) => authButton.BackColor = ControlPaint.Light(primaryColor);
            authButton.MouseLeave += (s, e) => authButton.BackColor = primaryColor;
            retryButton.MouseEnter += (s, e) => retryButton.BackColor = ControlPaint.Light(primaryColor);
            retryButton.MouseLeave += (s, e) => retryButton.BackColor = primaryColor;
        }

        private void OnAuthButtonClick(object sender, EventArgs e)
        {
            try
            {
                // Запуск браузера с URL авторизации
                Process.Start(new ProcessStartInfo
                {
                    FileName = "https://my-timecheck.ru/auth/desktop",
                    UseShellExecute = true
                });

                // Обновление UI
                statusLabel.Text = "Ожидание авторизации...";
                authButton.Visible = false;
                loadingSpinner.Visible = true;
                
                // Запуск проверки статуса
                authCheckTimer.Start();

                _logger.LogInformation("Authentication process started");
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Failed to start authentication process");
                ShowError("Не удалось открыть страницу авторизации");
            }
        }

        private void OnRetryButtonClick(object sender, EventArgs e)
        {
            // Сброс UI и повторная попытка
            statusLabel.Text = "Для начала работы необходимо авторизоваться";
            statusLabel.ForeColor = SystemColors.ControlText;
            retryButton.Visible = false;
            authButton.Visible = true;
            loadingSpinner.Visible = false;

            _logger.LogInformation("Authentication retry initiated");
        }

        private void CheckAuthStatus(object sender, EventArgs e)
        {
            // Проверка статуса авторизации
            if (_tokenManager.HasValidToken())
            {
                authCheckTimer.Stop();
                _logger.LogInformation("Authentication successful");
                this.DialogResult = DialogResult.OK;
                this.Close();
            }
        }

        private void ShowError(string message)
        {
            statusLabel.Text = message;
            statusLabel.ForeColor = Color.Red;
            authButton.Visible = false;
            retryButton.Visible = true;
            loadingSpinner.Visible = false;

            _logger.LogWarning($"Authentication error: {message}");
        }

        protected override void OnFormClosing(FormClosingEventArgs e)
        {
            base.OnFormClosing(e);
            authCheckTimer?.Stop();
            if (DialogResult != DialogResult.OK)
            {
                _logger.LogInformation("Authentication form closed without successful authentication");
            }
        }
    }
} 