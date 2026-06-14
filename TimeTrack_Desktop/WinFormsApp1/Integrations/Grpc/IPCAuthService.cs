using Grpc.Core;
using Microsoft.Extensions.Logging;
using TimeTracker.Domain;

namespace TimeTracker.Communication.Grpc
{
    public class IPCAuthService : AuthService.AuthServiceBase
    {
        private readonly AuthManager _authManager;
        private readonly ILogger<IPCAuthService> _logger;

        public IPCAuthService(AuthManager authManager, ILogger<IPCAuthService> logger)
        {
            _authManager = authManager;
            _logger = logger;
        }

        public override Task<AuthResponse> SetAuth(AuthRequest request, ServerCallContext context)
        {
            try
            {
                _logger.LogInformation("Received authentication request");

                if (request.Data.Contains("access_token="))
                {
                    var token = request.Data.Substring(request.Data.IndexOf("access_token=") + "access_token=".Length);
                    _authManager.HandleAuthCallback(token);
                    
                    _logger.LogInformation("Authentication successful");
                    return Task.FromResult(new AuthResponse { Success = true });
                }

                _logger.LogWarning("Invalid authentication data received");
                return Task.FromResult(new AuthResponse { Success = false });
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Error processing authentication request");
                return Task.FromResult(new AuthResponse { Success = false });
            }
        }
    }
}
