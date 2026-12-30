import { useEffect, useState } from "react";
import API from "./services/api";
import "./App.css";

import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid
} from "recharts";

function App() {
	

  const [merchantId, setMerchantId] = useState("Merchant1");
  const [amount, setAmount] = useState("500");
  const [algorithm, setAlgorithm] = useState("FIXED_WINDOW");

  const [summary, setSummary] = useState({
    totalTransactions: 0,
    allowedTransactions: 0,
    blockedTransactions: 0,
    successRate: 0,
    blockedRate: 0
  });

  const [transactions, setTransactions] = useState([]);
  const [benchmarkResults, setBenchmarkResults] = useState([]);

  // Isolated live algorithm visualizer; it never writes payment rows to PostgreSQL.
  const makeVisualizerSession = () => `${Date.now()}-${Math.random().toString(36).slice(2)}`;
  const [visualizerSession, setVisualizerSession] = useState(makeVisualizerSession);
  const [visualizerAlgorithm, setVisualizerAlgorithm] = useState("FIXED_WINDOW");
  const [visualizerMerchant, setVisualizerMerchant] = useState("Merchant1");
  const [visualizerClock, setVisualizerClock] = useState(0);
  const [visualizerEvents, setVisualizerEvents] = useState([]);
  const [visualizerLatest, setVisualizerLatest] = useState(null);
  const [visualizerLoading, setVisualizerLoading] = useState(false);
  const [visualizerError, setVisualizerError] = useState("");

  const [filterMerchant, setFilterMerchant] = useState("");
  const [filterAlgorithm, setFilterAlgorithm] = useState("");
  const [filterStatus, setFilterStatus] = useState("");
  const [filtering, setFiltering] = useState(false);

  const [loading, setLoading] = useState(false);
  const [benchmarkLoading, setBenchmarkLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [messageType, setMessageType] = useState("");

  // Load dashboard summary
  const loadSummary = async () => {
    try {
      const response = await API.get("/dashboard/summary");
      setSummary(response.data);
    } catch (error) {
      console.error("Dashboard loading error:", error);
    }
  };

  // Load transaction history
  const loadTransactions = async () => {
    try {
      const response = await API.get("/transactions");
      setTransactions(response.data);
    } catch (error) {
      console.error("Transaction loading error:", error);
    }
  };

  // Apply transaction filters
  const applyFilters = async () => {
    setFiltering(true);
    try {
      const params = {};
      if (filterMerchant.trim()) params.merchantId = filterMerchant.trim();
      if (filterAlgorithm) params.algorithm = filterAlgorithm;
      if (filterStatus) params.status = filterStatus;

      const response = await API.get("/transactions/filter", { params });
      setTransactions(Array.isArray(response.data) ? response.data : []);
      setMessage("");
      setMessageType("");
    } catch (error) {
      console.error("Transaction filter error:", error);
      setMessage(error.response?.data?.message || "Unable to filter transactions. Check the backend endpoint.");
      setMessageType("error");
    } finally {
      setFiltering(false);
    }
  };

  // Reset the selected filters and reload the complete transaction history.
  const resetFilters = () => {
    setFilterMerchant("");
    setFilterAlgorithm("");
    setFilterStatus("");
    loadTransactions();
  };

  // Refresh dashboard information
  const refreshDashboard = async () => {
    await Promise.all([
      loadSummary(),
      loadTransactions()
    ]);
  };

  // Simulate payment
  const makePayment = async (event) => {
    event.preventDefault();

    setLoading(true);
    setMessage("");

    try {
      const response = await API.post("/payments", {
        merchantId,
        amount: Number(amount),
        algorithm
      });

      setMessage(response.data.message || "Payment request completed.");
      setMessageType(response.data.allowed ? "success" : "error");

    } catch (error) {

      if (error.response) {
        const responseData = error.response.data;

        setMessage(
          responseData.message ||
          responseData.error ||
          "Payment request was blocked."
        );

        setMessageType("error");

      } else {
        setMessage("Cannot connect to backend. Check whether Spring Boot is running.");
        setMessageType("error");
      }

    } finally {
      await refreshDashboard();
      setLoading(false);
    }
  };

  const sendVisualizerRequest = async () => {
    // Use real elapsed time so waiting in the browser advances the limiter window.
    // Keep a manually advanced simulation clock if it is ahead of wall-clock time.
    const timestamp = Math.max(Date.now(), visualizerClock);
    if (!visualizerMerchant.trim()) {
      setVisualizerError("Enter a merchant ID before sending requests.");
      return;
    }
    setVisualizerLoading(true);
    setVisualizerError("");
    try {
      const response = await API.post("/visualizer/step", {
        sessionId: visualizerSession,
        merchantId: visualizerMerchant.trim(),
        algorithm: visualizerAlgorithm,
        timestamp
      });
      setVisualizerClock(timestamp);
      const event = { ...response.data, timestamp, requestNumber: visualizerEvents.length + 1 };
      setVisualizerLatest(event);
      setVisualizerEvents((current) => [
        { ...response.data, timestamp, requestNumber: current.length + 1 },
        ...current
      ].slice(0, 100));
    } catch (error) {
      setVisualizerError(error.response?.data?.error || error.response?.data?.message ||
        "Visualizer request failed. Check that the Spring Boot backend is running.");
    } finally {
      setVisualizerLoading(false);
    }
  };

  const sendVisualizerBurst = async () => {
    if (!visualizerMerchant.trim()) {
      setVisualizerError("Enter a merchant ID before sending requests.");
      return;
    }
    setVisualizerLoading(true);
    setVisualizerError("");
    try {
      // A burst shares one timestamp so all requests belong to the same instant.
      const burstTimestamp = Math.max(Date.now(), visualizerClock);
      const created = [];
      for (let index = 0; index < 10; index += 1) {
        const response = await API.post("/visualizer/step", {
          sessionId: visualizerSession,
          merchantId: visualizerMerchant.trim(),
          algorithm: visualizerAlgorithm,
          timestamp: burstTimestamp
        });
        created.push(response.data);
      }
      setVisualizerClock(burstTimestamp);
      setVisualizerEvents((current) => [
        ...created.map((event, index) => ({
          ...event,
          timestamp: burstTimestamp,
          requestNumber: current.length + index + 1
        })).reverse(),
        ...current
      ].slice(0, 100));
      setVisualizerLatest(created[created.length - 1]);
    } catch (error) {
      setVisualizerError(error.response?.data?.error || "Unable to complete the request burst.");
    } finally {
      setVisualizerLoading(false);
    }
  };

  const advanceVisualizerTime = async (milliseconds = 1000) => {
    const nextClock = Math.max(Date.now(), visualizerClock) + milliseconds;
    setVisualizerLoading(true);
    setVisualizerError("");
    try {
      const response = await API.post("/visualizer/advance", {
        sessionId: visualizerSession,
        merchantId: visualizerMerchant.trim() || "Merchant1",
        algorithm: visualizerAlgorithm,
        timestamp: nextClock
      });
      setVisualizerClock(nextClock);
      // A clock advance changes algorithm state but is NOT an incoming request.
      // Keep the last request decision while refreshing the displayed counters/tokens.
      setVisualizerLatest((previous) => ({
        ...(previous || {}),
        ...response.data,
        accepted: previous?.accepted ?? null,
        requestNumber: previous?.requestNumber
      }));
    } catch (error) {
      setVisualizerError(error.response?.data?.message || error.response?.data?.error ||
        "Unable to advance the visualizer clock.");
    } finally {
      setVisualizerLoading(false);
    }
  };

  const resetVisualizer = async () => {
    const oldSession = visualizerSession;
    try {
      await API.delete(`/visualizer/${encodeURIComponent(oldSession)}`);
    } catch (error) {
      console.warn("Visualizer reset could not reach backend:", error);
    }
    setVisualizerSession(makeVisualizerSession());
    setVisualizerClock(0);
    setVisualizerEvents([]);
    setVisualizerLatest(null);
    setVisualizerError("");
  };

  // Run benchmark comparison
  const runBenchmark = async () => {

    setBenchmarkLoading(true);
    setMessage("");

    try {
      const response = await API.get("/benchmark/compare", {
        params: {
          limit: 5,
          windowSize: 10000,
          totalRequests: 10000
        }
      });

      const data = response.data;

      setBenchmarkResults(
        Array.isArray(data) ? data : data.results || []
      );

      setMessage("Benchmark completed successfully.");
      setMessageType("success");

    } catch (error) {
      console.error("Benchmark error:", error);

      setMessage("Unable to run benchmark. Check the backend.");
      setMessageType("error");

    } finally {
      setBenchmarkLoading(false);
    }
  };

  // Load dashboard when application starts
  useEffect(() => {
	const loadDashboard=async()=>{
		
   await refreshDashboard();
	}
	loadDashboard();
  }, []);

  // Format timestamp
  const formatDate = (timestamp) => {
    if (!timestamp) return "-";

    return new Date(Number(timestamp)).toLocaleString();
  };

  return (
    <div className="app">

      {/* Header */}
      <header className="header">
        <div>
          <h1>ApiRateManager</h1>
          <p>Payment Gateway Rate Limiting Dashboard</p>
        </div>

		
      </header>

      <main className="container">

        {/* Dashboard Summary */}
        <section className="summary-grid">

          <div className="summary-card">
            <h3>Total Requests</h3>
            <h2>{summary.totalTransactions}</h2>
          </div>

          <div className="summary-card success-card">
            <h3>Allowed Requests</h3>
            <h2>{summary.allowedTransactions}</h2>
          </div>

          <div className="summary-card blocked-card">
            <h3>Blocked Requests</h3>
            <h2>{summary.blockedTransactions}</h2>
          </div>

          <div className="summary-card">
            <h3>Success Rate</h3>
            <h2>{Number(summary.successRate || 0).toFixed(2)}%</h2>
          </div>

          <div className="summary-card">
            <h3>Blocked Rate</h3>
            <h2>{Number(summary.blockedRate || 0).toFixed(2)}%</h2>
          </div>

        </section>

        {/* Payment Simulation */}
        <section className="panel">

          <h2>Payment Simulation</h2>

          <p className="section-description">
            Send payment requests and test different rate-limiting algorithms.
          </p>

          <form onSubmit={makePayment}>

            <div className="form-grid">

              <div className="form-group">
                <label>Merchant ID</label>

                <input
                  type="text"
                  value={merchantId}
                  onChange={(event) =>
                    setMerchantId(event.target.value)
                  }
                  required
                />
              </div>

              <div className="form-group">
                <label>Payment Amount</label>

                <input
                  type="number"
                  min="0.01"
                  step="0.01"
                  value={amount}
                  onChange={(event) =>
                    setAmount(event.target.value)
                  }
                  required
                />
              </div>

              <div className="form-group">
                <label>Rate Limiting Algorithm</label>

                <select
                  value={algorithm}
                  onChange={(event) =>
                    setAlgorithm(event.target.value)
                  }
                >
                  <option value="FIXED_WINDOW">
                    Fixed Window
                  </option>

                  <option value="SLIDING_WINDOW">
                    Sliding Window
                  </option>

                  <option value="TOKEN_BUCKET">
                    Token Bucket
                  </option>
                </select>
              </div>

            </div>

            <button
              type="submit"
              className="primary-button"
              disabled={loading}
            >
              {loading ? "Processing..." : "Pay Now"}
            </button>

          </form>

          {message && (
            <div className={`message ${messageType}`}>
              {message}
            </div>
          )}

        </section>

        {/* Live Algorithm Visualizer */}
        <section className="panel visualizer-panel">
          <div className="section-heading">
            <div>
              <h2>Live Algorithm Visualizer</h2>
              <p className="section-description">
                Send requests one by one or as a burst. Watch every decision and the algorithm's internal state.
                This teaching simulation is separate from payment transactions and PostgreSQL history.
                Fixed Window resets at 10 seconds; Sliding Window uses a weighted previous-window count; Token Bucket refills at 0.5 tokens/second.
              </p>
            </div>
            <span className="visualizer-clock">Simulation time: {visualizerClock ? new Date(visualizerClock).toLocaleTimeString() : "Not started"}</span>
          </div>

          <div className="visualizer-controls">
            <div className="form-group">
              <label>Algorithm</label>
              <select value={visualizerAlgorithm} onChange={(event) => {
                setVisualizerAlgorithm(event.target.value);
                resetVisualizer();
              }}>
                <option value="FIXED_WINDOW">Fixed Window</option>
                <option value="SLIDING_WINDOW">Sliding Window</option>
                <option value="TOKEN_BUCKET">Token Bucket</option>
              </select>
            </div>
            <div className="form-group">
              <label>Merchant ID</label>
              <input value={visualizerMerchant} onChange={(event) => setVisualizerMerchant(event.target.value)} />
            </div>
            <div className="visualizer-actions">
              <button className="primary-button" onClick={() => sendVisualizerRequest()} disabled={visualizerLoading}>
                {visualizerLoading ? "Sending..." : "Send Request"}
              </button>
              <button className="secondary-button" onClick={sendVisualizerBurst} disabled={visualizerLoading}>
                Send 10-request burst
              </button>
              <button className="secondary-button" onClick={() => advanceVisualizerTime(1000)} disabled={visualizerLoading}>
                Advance 1 second
              </button>
              <button className="secondary-button" onClick={() => advanceVisualizerTime(10000)} disabled={visualizerLoading}>
                Advance 10 seconds
              </button>
              <button className="secondary-button" onClick={resetVisualizer} disabled={visualizerLoading}>
                Reset
              </button>
            </div>
          </div>

          {visualizerError && <div className="message error">{visualizerError}</div>}

          <div className="visualizer-state-grid">
            <div className="visualizer-state-card"><span>Algorithm</span><strong>{visualizerAlgorithm.replaceAll("_", " ")}</strong></div>
            <div className="visualizer-state-card"><span>Requests shown</span><strong>{visualizerEvents.length}</strong></div>
            <div className="visualizer-state-card">
              <span>Last decision</span>
              <strong className={visualizerLatest ? (visualizerLatest.accepted ? "accepted-text" : "blocked-text") : ""}>
                {visualizerLatest?.accepted === true ? "ACCEPTED" : visualizerLatest?.accepted === false ? "BLOCKED" : "Waiting for request"}
              </strong>
            </div>
            <div className="visualizer-state-card"><span>Current state</span><strong>{visualizerLatest?.stateLabel || "No requests yet"}</strong></div>
          </div>

          {visualizerLatest && (
            <div className="visualizer-detail">
              <h3>Algorithm state after latest request</h3>
              {visualizerAlgorithm === "FIXED_WINDOW" && (
                <div className="metric-grid">
                  <div><span>Window start</span><b>{visualizerLatest.windowStart} ms</b></div>
                  <div><span>Window ends</span><b>{visualizerLatest.windowEnd} ms</b></div>
                  <div><span>Count before</span><b>{visualizerLatest.countBefore}</b></div>
                  <div><span>Current count</span><b>{visualizerLatest.currentCount} / {visualizerLatest.limit}</b></div>
                  <div><span>Remaining requests</span><b>{visualizerLatest.remaining}</b></div>
                  <div><span>Elapsed in window</span><b>{visualizerLatest.elapsedInWindowMs} ms</b></div>
                </div>
              )}
              {visualizerAlgorithm === "SLIDING_WINDOW" && (
                <div className="metric-grid">
                  <div><span>Previous window count</span><b>{visualizerLatest.previousCount}</b></div>
                  <div><span>Previous window weight</span><b>{visualizerLatest.previousWindowWeight}</b></div>
                  <div><span>Current window count</span><b>{visualizerLatest.currentCount}</b></div>
                  <div><span>Estimated request count</span><b>{visualizerLatest.estimatedCount} / {visualizerLatest.limit}</b></div>
                  <div><span>Remaining (estimated)</span><b>{visualizerLatest.remaining}</b></div>
                  <div><span>Elapsed in window</span><b>{visualizerLatest.elapsedInWindowMs} ms</b></div>
                </div>
              )}
              {visualizerAlgorithm === "TOKEN_BUCKET" && (
                <>
                  <div className="token-track" aria-label="Token bucket level">
                    {Array.from({ length: visualizerLatest.capacity }, (_, index) => (
                      <span key={index} className={index < Math.floor(visualizerLatest.tokensAfter) ? "token filled" : "token"} />
                    ))}
                  </div>
                  <div className="metric-grid">
                    <div><span>Tokens before refill</span><b>{visualizerLatest.tokensBeforeRefill}</b></div>
                    <div><span>Tokens refilled</span><b>+{visualizerLatest.refillAdded}</b></div>
                    <div><span>Tokens before consume</span><b>{visualizerLatest.tokensBeforeConsume}</b></div>
                    <div><span>Tokens after request</span><b>{visualizerLatest.tokensAfter} / {visualizerLatest.capacity}</b></div>
                    <div><span>Refill rate</span><b>{visualizerLatest.refillRatePerSecond} tokens/sec</b></div>
                    <div><span>Elapsed since last request</span><b>{visualizerLatest.elapsedSinceLastRequestMs} ms</b></div>
                  </div>
                </>
              )}
              <p className="visualizer-explanation">{visualizerLatest.explanation}</p>
            </div>
          )}

          <h3 className="chart-title">Incoming request timeline</h3>
          <div className="table-wrapper">
            <table className="visualizer-table">
              <thead><tr><th>Request</th><th>Virtual time</th><th>Algorithm</th><th>Decision</th><th>State after request</th><th>What happened</th></tr></thead>
              <tbody>
                {visualizerEvents.length === 0 ? (
                  <tr><td colSpan="6" className="empty-message">No visualizer requests yet. Click “Send Request” or “Send 10-request burst”.</td></tr>
                ) : visualizerEvents.map((event, index) => (
                  <tr key={`${event.timestamp}-${index}`}>
                    <td>#{event.requestNumber}</td>
                    <td>{new Date(event.timestamp).toLocaleTimeString()}</td>
                    <td>{event.algorithm.replaceAll("_", " ")}</td>
                    <td><span className={`status ${event.accepted ? "success" : "blocked"}`}>{event.accepted ? "ACCEPTED" : "BLOCKED"}</span></td>
                    <td>{event.stateLabel}</td>
                    <td className="visualizer-explanation-cell">{event.explanation}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>

        {/* Benchmark Section */}
        <section className="panel">

          <div className="section-heading">
            <div>
              <h2>Algorithm Benchmark</h2>
              <p className="section-description">
                Compare all four implementations. Results are averaged over seven measured runs after three warm-up passes.
                Latency is shown in microseconds (µs), execution time in milliseconds (ms), and throughput in requests/second.
                Heap delta is only an estimate of heap change during a run, not exact allocated bytes.
                Average latency is the mean time per request; P95/P99 are latency percentiles; maximum latency is the slowest request.
              </p>
            </div>

            <button
              className="primary-button"
              onClick={runBenchmark}
              disabled={benchmarkLoading}
            >
              {benchmarkLoading
                ? "Running Benchmark..."
                : "Run Benchmark"}
            </button>
          </div>

          {benchmarkResults.length > 0 && (
            <>
              <h3 className="chart-title">
                Execution Time Comparison
              </h3>

              <div className="chart-container">

                <ResponsiveContainer width="100%" height={300}>
                  <BarChart data={benchmarkResults}>

                    <CartesianGrid strokeDasharray="3 3" />

                    <XAxis
                      dataKey="algorithmName"
                      interval={0}
                      angle={-12}
                      textAnchor="end"
                      height={65}
                    />

                    <YAxis />

                    <Tooltip />

                    <Bar
                      dataKey="executionTimeNanos"
                      fill="#4263eb"
                      name="Execution Time (ns)"
                    />

                  </BarChart>
                </ResponsiveContainer>

              </div>

              <h3 className="chart-title">
                Benchmark Results
              </h3>

              <div className="table-wrapper">

                <table>
                  <thead>
                    <tr>
                      <th>Algorithm</th>
                      <th>Total Requests</th>
                      <th>Allowed</th>
                      <th>Blocked</th>
                      <th>Execution Time (ms)</th>
                      <th>Average Latency (µs)</th>
                      <th>Throughput (req/sec)</th>
                      <th>P95 Latency (µs)</th>
                      <th>P99 Latency (µs)</th>
                      <th>Max Latency (µs)</th>
                      <th>Heap Delta Estimate (bytes)</th>
                    </tr>
                  </thead>

                  <tbody>
                    {benchmarkResults.map((result, index) => (
                      <tr key={index}>
                        <td>{result.algorithmName}</td>
                        <td>{result.totalRequests}</td>
                        <td>{result.allowedRequests}</td>
                        <td>{result.blockedRequests}</td>
                        <td>{(result.executionTimeNanos / 1_000_000).toFixed(3)}</td>
                        <td>{(result.averageLatencyNanos / 1000).toFixed(3)}</td>
                        <td>{Number(result.throughput || 0).toFixed(2)}</td>
                        <td>{(result.p95LatencyNanos / 1000).toFixed(3)}</td>
                        <td>{(result.p99LatencyNanos / 1000).toFixed(3)}</td>
                        <td>{(result.maxLatencyNanos / 1000).toFixed(3)}</td>
                        <td>{result.memoryUsedBytes}</td>
                      </tr>
                    ))}
                  </tbody>

                </table>

              </div>
            </>
          )}

        </section>

        {/* Transaction History */}
        <section className="panel">

          <h2>Transaction History</h2>

          <p className="section-description">
            View payment requests stored in the PostgreSQL database.
          </p>

          <div className="filter-grid">

            <input
              type="text"
              placeholder="Filter by Merchant ID"
              value={filterMerchant}
              onChange={(event) =>
                setFilterMerchant(event.target.value)
              }
            />

            <select
              value={filterAlgorithm}
              onChange={(event) =>
                setFilterAlgorithm(event.target.value)
              }
            >
              <option value="">All Algorithms</option>
              <option value="FIXED_WINDOW">Fixed Window</option>
              <option value="SLIDING_WINDOW">Sliding Window</option>
              <option value="TOKEN_BUCKET">Token Bucket</option>
            </select>

            <select value={filterStatus} onChange={(event) => setFilterStatus(event.target.value)}>
              <option value="">All Statuses</option>
              <option value="SUCCESS">SUCCESS</option>
              <option value="BLOCKED">BLOCKED</option>
            </select>

            <button
              className="primary-button"
              onClick={applyFilters}
              disabled={filtering}
            >
              {filtering ? "Applying..." : "Apply Filters"}
            </button>

            <button
              className="secondary-button"
              onClick={resetFilters}
            >
              Reset
            </button>

          </div>

          <div className="table-wrapper">

            <table>

              <thead>
                <tr>
                  <th>ID</th>
                  <th>Transaction ID</th>
                  <th>Merchant ID</th>
                  <th>Amount</th>
                  <th>Algorithm</th>
                  <th>Status</th>
                  <th>Result</th>
                  <th>Timestamp</th>
                </tr>
              </thead>

              <tbody>

                {transactions.length === 0 ? (
                  <tr>
                    <td colSpan="8" className="empty-message">
                      No transactions found.
                    </td>
                  </tr>
                ) : (
                  transactions.map((transaction) => (

                    <tr key={transaction.id}>

                      <td>{transaction.id}</td>

                      <td>
                        {transaction.transactionId || "-"}
                      </td>

                      <td>{transaction.merchantId}</td>

                      <td>
                        ₹{Number(transaction.amount).toFixed(2)}
                      </td>

                      <td>{transaction.algorithm}</td>

                      <td>
                        <span
                          className={
                            transaction.allowed
                              ? "status success"
                              : "status blocked"
                          }
                        >
                          {transaction.status}
                        </span>
                      </td>

                      <td>
                        {transaction.allowed ? "Allowed" : "Blocked"}
                      </td>

                      <td>{formatDate(transaction.timestamp)}</td>

                    </tr>

                  ))
                )}

              </tbody>

            </table>

          </div>

        </section>

      </main>

      <footer>
        ApiRateManager | Payment Gateway Rate Limiting Project
      </footer>

    </div>
  );
  
}

export default App;