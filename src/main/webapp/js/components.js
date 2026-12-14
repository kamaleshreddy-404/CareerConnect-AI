/**
 * CareerConnect AI - Reusable React Components
 * Dynamic AI Resume ATS Widget & Live Database Admin Analytics
 */

const { useState, useEffect } = React;

function getCtxPath() {
  const meta = document.querySelector('meta[name="ctx"]');
  return meta ? meta.getAttribute('content') : '/CareerConnectAI';
}

// 1. AI Resume Score & ATS Suggestions Widget
function AIResumeAnalyzerWidget() {
  const [resumeText, setResumeText] = useState('');
  const [targetRole, setTargetRole] = useState('Software Engineer');
  const [loading, setLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState('');
  const [result, setResult] = useState(null);

  const handleAnalyze = (e) => {
    e.preventDefault();
    if (!resumeText.trim()) return;
    setLoading(true);
    setErrorMsg('');

    const formData = new URLSearchParams();
    formData.append('resumeText', resumeText);
    formData.append('targetRole', targetRole);

    fetch(getCtxPath() + '/api/ai-resume', {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      body: formData
    })
    .then(res => {
      if (!res.ok) throw new Error('HTTP ' + res.status);
      return res.json();
    })
    .then(data => {
      setResult(data);
      setLoading(false);
    })
    .catch(() => {
      setErrorMsg('Unable to reach backend /api/ai-resume endpoint right now.');
      setLoading(false);
    });
  };

  return (
    <div className="card" style={{ borderTop: '4px solid var(--primary)' }}>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: '12px', marginBottom: '16px' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
          <div style={{ width: '40px', height: '40px', borderRadius: '10px', background: 'var(--primary-light)', color: 'var(--primary)', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M12 2v4M12 18v4M4.93 4.93l2.83 2.83M16.24 16.24l2.83 2.83M2 12h4M18 12h4M4.93 19.07l2.83-2.83M16.24 7.76l2.83-2.83"/></svg>
          </div>
          <div>
            <h3 style={{ fontSize: '20px' }}>AI Resume Match & ATS Quick Scanner</h3>
            <p style={{ fontSize: '13px', color: 'var(--text-muted)' }}>Scan resume text against target role keywords or upload PDF in the Advanced Analyzer</p>
          </div>
        </div>
        <a href={getCtxPath() + '/resume-analyzer.jsp'} className="btn btn-outline btn-sm">Open PDF Analyzer & History →</a>
      </div>

      <form onSubmit={handleAnalyze}>
        <div className="form-group">
          <label className="form-label">Target Role / Category</label>
          <select className="form-control" value={targetRole} onChange={e => setTargetRole(e.target.value)}>
            <option value="Software Engineer">Software Engineering (Java / Web)</option>
            <option value="Data Scientist">Data Science & Analytics</option>
            <option value="AI / ML Engineer">AI / Machine Learning</option>
            <option value="Cloud DevOps">Cloud Computing & DevOps</option>
            <option value="Web Developer">Frontend & Full-Stack Web</option>
          </select>
        </div>

        <div className="form-group">
          <label className="form-label">Paste Resume Content / Technical Skills</label>
          <textarea
            className="form-control"
            rows="4"
            placeholder="Paste your skills, projects, education, or resume summary (e.g. B.Tech CS, Java, Spring Boot, React, MySQL, Git)..."
            value={resumeText}
            onChange={e => setResumeText(e.target.value)}
            required
          ></textarea>
        </div>

        <button type="submit" className="btn btn-primary btn-lg" style={{ width: '100%' }} disabled={loading}>
          {loading ? 'Analyzing Resume...' : 'Run ATS Resume Scan'}
        </button>
      </form>

      {errorMsg && (
        <div className="alert alert-warning" style={{ marginTop: '16px' }}>{errorMsg}</div>
      )}

      {result && (
        <div style={{ marginTop: '24px', paddingTop: '24px', borderTop: '1px solid var(--border-color)' }}>
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '16px', flexWrap: 'wrap', gap: '12px' }}>
            <div>
              <span className="badge badge-applied" style={{ fontSize: '12px' }}>{result.atsStatus}</span>
              <span className="tag" style={{ marginLeft: '8px' }}>Engine: {result.analysisSource || 'RULE_BASED_ATS'}</span>
              <h4 style={{ fontSize: '18px', marginTop: '6px' }}>ATS Match Score: {result.score}%</h4>
            </div>
            <div style={{ width: '64px', height: '64px', borderRadius: '50%', background: result.score >= 80 ? '#10b981' : (result.score >= 60 ? '#f59e0b' : '#ef4444'), color: 'white', display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: '20px', fontWeight: '800' }}>
              {result.score}%
            </div>
          </div>

          <div style={{ marginBottom: '16px' }}>
            <h5 style={{ fontSize: '14px', marginBottom: '8px', color: 'var(--success)' }}>✔ Matched Keywords</h5>
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: '6px' }}>
              {(result.matchedKeywords || []).map((kw, i) => (
                <span key={i} className="tag tag-success">{kw}</span>
              ))}
            </div>
          </div>

          {(result.missingKeywords || []).length > 0 && (
            <div style={{ marginBottom: '16px' }}>
              <h5 style={{ fontSize: '14px', marginBottom: '8px', color: 'var(--danger)' }}>⚠ Missing Target Keywords</h5>
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: '6px' }}>
                {result.missingKeywords.map((kw, i) => (
                  <span key={i} className="tag tag-danger">{kw}</span>
                ))}
              </div>
            </div>
          )}

          <div>
            <h5 style={{ fontSize: '14px', marginBottom: '8px' }}>💡 Improvement Recommendations</h5>
            <ul style={{ paddingLeft: '20px', fontSize: '13px', color: 'var(--text-muted)' }}>
              {(result.suggestions || []).map((sug, i) => (
                <li key={i} style={{ marginBottom: '4px' }}>{sug}</li>
              ))}
            </ul>
          </div>
        </div>
      )}
    </div>
  );
}

// 2. Live Database Admin Analytics Widget (No hardcoded fake counts)
function PlatformAnalyticsWidget() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetch(getCtxPath() + '/admin/stats')
      .then(res => res.json())
      .then(data => {
        setStats(data);
        setLoading(false);
      })
      .catch(() => setLoading(false));
  }, []);

  if (loading) {
    return <div className="card" style={{ marginBottom: '24px' }}>Loading live platform database statistics...</div>;
  }

  const s = stats || { totalUsers: 0, totalRecruiters: 0, totalJobs: 0, totalApplications: 0 };

  return (
    <div className="grid grid-4" style={{ marginBottom: '32px' }}>
      <div className="stat-card">
        <div className="stat-icon">👥</div>
        <div>
          <div className="stat-val">{s.totalUsers}</div>
          <div className="stat-label">Registered Candidates</div>
        </div>
      </div>
      <div className="stat-card">
        <div className="stat-icon">🏢</div>
        <div>
          <div className="stat-val">{s.totalRecruiters}</div>
          <div className="stat-label">Partner Recruiters</div>
        </div>
      </div>
      <div className="stat-card">
        <div className="stat-icon">💼</div>
        <div>
          <div className="stat-val">{s.totalJobs}</div>
          <div className="stat-label">Total Job Postings</div>
        </div>
      </div>
      <div className="stat-card">
        <div className="stat-icon">📄</div>
        <div>
          <div className="stat-val">{s.totalApplications}</div>
          <div className="stat-label">Submitted Applications</div>
        </div>
      </div>
    </div>
  );
}

window.renderAIResumeAnalyzer = function(elementId) {
  const target = document.getElementById(elementId);
  if (target) {
    ReactDOM.render(<AIResumeAnalyzerWidget />, target);
  }
};

window.renderPlatformAnalytics = function(elementId) {
  const target = document.getElementById(elementId);
  if (target) {
    ReactDOM.render(<PlatformAnalyticsWidget />, target);
  }
};
