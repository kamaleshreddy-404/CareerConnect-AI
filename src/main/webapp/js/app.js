/**
 * CareerConnect AI - Core Global Application Script
 * Theme Toggling, Mobile Menu, Toast Notifications, Modal Control
 */

(function applyInstantTheme() {
  const savedTheme = localStorage.getItem('careerconnect_theme') || 'light';
  document.documentElement.setAttribute('data-theme', savedTheme);
  document.documentElement.style.colorScheme = savedTheme;
})();

document.addEventListener('DOMContentLoaded', () => {
  initTheme();
  initToastFromUrl();
});

function initTheme() {
  const savedTheme = localStorage.getItem('careerconnect_theme') || 'light';
  document.documentElement.setAttribute('data-theme', savedTheme);
  document.documentElement.style.colorScheme = savedTheme;
  updateThemeIcon(savedTheme);
}

function toggleTheme() {
  const currentTheme = document.documentElement.getAttribute('data-theme') || 'light';
  const newTheme = currentTheme === 'light' ? 'dark' : 'light';
  document.documentElement.setAttribute('data-theme', newTheme);
  document.documentElement.style.colorScheme = newTheme;
  localStorage.setItem('careerconnect_theme', newTheme);
  updateThemeIcon(newTheme);
}

function updateThemeIcon(theme) {
  const themeToggles = document.querySelectorAll('.theme-toggle');
  themeToggles.forEach(toggle => {
    toggle.innerHTML = theme === 'dark'
      ? '<svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="5"/><line x1="12" y1="1" x2="12" y2="3"/><line x1="12" y1="21" x2="12" y2="23"/><line x1="1" y1="12" x2="3" y2="12"/><line x1="21" y1="12" x2="23" y2="12"/><line x1="4.22" y1="19.78" x2="5.64" y2="18.36"/><line x1="18.36" y1="5.64" x2="19.78" y2="4.22"/></svg>'
      : '<svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>';
  });
}

function toggleMobileNav() {
  const nav = document.getElementById('primaryNavLinks');
  if (nav) nav.classList.toggle('open');
}

function showToast(message, type = 'info') {
  let container = document.querySelector('.toast-container');
  if (!container) {
    container = document.createElement('div');
    container.className = 'toast-container';
    document.body.appendChild(container);
  }

  const toast = document.createElement('div');
  toast.className = `toast toast-${type}`;
  toast.innerHTML = `
    <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
    <span></span>
  `;
  toast.querySelector('span').textContent = message;

  container.appendChild(toast);

  setTimeout(() => {
    toast.style.opacity = '0';
    toast.style.transform = 'translateY(10px)';
    setTimeout(() => toast.remove(), 300);
  }, 4200);
}

function initToastFromUrl() {
  const params = new URLSearchParams(window.location.search);
  const msg = params.get('msg');
  if (!msg) return;

  const messages = {
    'registered': 'Registration successful! Please login to continue.',
    'recruiter_registered': 'Recruiter account created! Check verification status in your portal.',
    'logged_out': 'You have been logged out securely.',
    'password_reset': 'Password reset successful! You can now log in.',
    'password_changed': 'Account password updated securely.',
    'invalid_current_password': 'Your current password was incorrect.',
    'weak_password': 'Password must be 8+ characters with uppercase, lowercase, digit & special char.',
    'password_mismatch': 'New password and confirmation do not match.',
    'password_reuse': 'New password must differ from your current password.',
    'applied_success': 'Job application submitted successfully!',
    'already_applied': 'You have already applied for this opening.',
    'job_posted': 'Job posting published successfully!',
    'job_updated': 'Job posting updated successfully.',
    'job_deleted': 'Job posting deleted.',
    'job_saved': 'Job added to your Saved Jobs.',
    'job_unsaved': 'Job removed from Saved Jobs.',
    'profile_updated': 'Candidate profile saved successfully!',
    'resume_uploaded': 'PDF Resume uploaded, validated & analyzed!',
    'invalid_pdf': 'Please upload a valid PDF document (.pdf magic header required).',
    'pdf_too_large': 'PDF file size exceeds the 5 MB limit.',
    'empty_resume_input': 'Please upload a valid PDF or paste resume text to analyze.',
    'invalid_url': 'Links must start with http:// or https://',
    'invalid_date': 'Please enter a valid date/time in the requested format.',
    'status_updated': 'Application workflow status updated & candidate notified.',
    'application_withdrawn': 'Application withdrawn successfully.',
    'interview_scheduled': 'Interview scheduled & candidate notified!',
    'feedback_saved': 'Interview evaluation feedback recorded.',
    'company_updated': 'Company profile updated.',
    'recruiter_updated': 'Recruiter verification status updated.',
    'recruiter_unapproved': 'Your recruiter account is pending Admin approval before managing jobs or applicants.',
    'unauthorized_action': 'You are not authorized to perform this action.',
    'job_flagged': 'Job moderation status updated.',
    'user_updated': 'User account status updated.',
    'category_added': 'Job category added.',
    'category_updated': 'Job category updated.',
    'category_deleted': 'Job category removed.',
    'category_in_use': 'Cannot delete category while job postings still reference it.',
    'feedback_updated': 'Feedback ticket updated & user notified.',
    'feedback_sent': 'Thank you! Your message has been submitted to Admin.',
    'settings_updated': 'System settings saved.',
    'notifications_read': 'Notification status updated.',
    'analysis_complete': 'ATS Resume Analysis complete!',
    'guidance_ready': 'AI Career Guidance roadmap generated & saved!',
    'skill_gap_ready': 'Skill Gap Analysis report updated!',
    'apply_error': 'Could not submit application (opening may be closed).',
    'error': 'Unable to process request. Please review inputs.'
  };

  if (messages[msg]) {
    const isErr = msg.startsWith('invalid_') || msg === 'pdf_too_large' || msg === 'already_applied'
      || msg === 'empty_resume_input' || msg === 'category_in_use' || msg === 'recruiter_unapproved'
      || msg === 'unauthorized_action' || msg === 'apply_error' || msg === 'error'
      || msg === 'weak_password' || msg === 'password_mismatch' || msg === 'password_reuse';
    showToast(messages[msg], isErr ? 'info' : 'success');
  }
}

function togglePasswordVisibility(inputId, btn) {
  const input = document.getElementById(inputId);
  if (!input) return;
  const hidden = input.type === 'password';
  input.type = hidden ? 'text' : 'password';
  if (btn) btn.textContent = hidden ? 'Hide' : 'Show';
}

function openModal(modalId) {
  const modal = document.getElementById(modalId);
  if (modal) modal.classList.add('active');
}

function closeModal(modalId) {
  const modal = document.getElementById(modalId);
  if (modal) modal.classList.remove('active');
}
