using Microsoft.Extensions.Logging;
using TimeTracker.Forms;

namespace TimeTracker.Domain
{
    public class AuthManager
    {
        private readonly AccessTokenManager _tokenManager;
        private readonly ILogger<AuthManager> _logger;
        private readonly SendEventsOptions _eventsOptions;
        private readonly ILogger<AuthForm> _formLogger;

        public AuthManager(
            AccessTokenManager tokenManager, 
            ILogger<AuthManager> logger,
            SendEventsOptions eventsOptions,
            ILogger<AuthForm> formLogger)
        {
            _tokenManager = tokenManager;
            _logger = logger;
            _eventsOptions = eventsOptions;
            _formLogger = formLogger;
        }

        public async Task<bool> EnsureAuthorized()
        {
            try
            {
                if (_tokenManager.HasValidToken())
                {
                    _logger.LogInformation("Using existing valid token");
                    return true;
                }

                using (var authForm = new AuthForm(_tokenManager, _formLogger))
                {
                    if (authForm.ShowDialog() == DialogResult.OK)
                    {
                        _logger.LogInformation("User successfully authorized");
                        return true;
                    }
                }

                _logger.LogWarning("User authorization failed or was cancelled");
                return false;
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Error during authorization process");
                return false;
            }
        }

        public void HandleAuthCallback(string token)
        {
            try
            {
                if (string.IsNullOrEmpty(token))
                {
                    _logger.LogError("Received empty token");
                    throw new ArgumentException("Token cannot be empty");
                }

                _eventsOptions.AccessToken = token;
                _eventsOptions.SendEvents = true;
                _tokenManager.WriteAccessToken(token);
                
                _logger.LogInformation("Authorization token successfully processed");
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Failed to process authorization token");
                throw;
            }
        }

        public void Logout()
        {
            try
            {
                _tokenManager.ClearToken();
                _eventsOptions.AccessToken = null;
                _eventsOptions.SendEvents = false;
                
                _logger.LogInformation("User logged out successfully");
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Error during logout");
                throw;
            }
        }
    }
} 