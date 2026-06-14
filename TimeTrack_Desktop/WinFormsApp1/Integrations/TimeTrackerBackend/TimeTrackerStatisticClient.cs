using Microsoft.Extensions.Options;
using System.Text;
using System.Text.Json;
using TimeTracker.Data.Entities;

namespace TimeTracker.Integrations.TimeTrackerBackend
{
    public class TimeTrackerStatisticClient : ITimeTrackerStatisticClient
    {
        private readonly TimeTrackerServerOptions _options;
        private readonly SendEventsOptions _sendEventsOptions;
        private readonly HttpClient _client;

        public TimeTrackerStatisticClient(IOptions<TimeTrackerServerOptions> options, SendEventsOptions sendEventsOptions, HttpClient client)
        {
            _options = options.Value;
            _sendEventsOptions = sendEventsOptions;
            _client = client;
        }

        public bool TrySend(IEnumerable<AppSessionEntity> appSessions)
        {
            _client.DefaultRequestHeaders.Authorization = new System.Net.Http.Headers.AuthenticationHeaderValue("Bearer", _sendEventsOptions.AccessToken);

            var json = JsonSerializer.Serialize(appSessions, new JsonSerializerOptions() { PropertyNamingPolicy = JsonNamingPolicy.CamelCase });

            var status = _client.PostAsync(_options.Endpoint, new StringContent(json, Encoding.UTF8, "application/json")).Result;
            
            return status.StatusCode is System.Net.HttpStatusCode.OK;
        }
    }
}
