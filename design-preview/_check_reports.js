function reportsHTML() {
    const files = [
      {name: 'fleet_mission_report_20261212_172529.html', kind: 'Fleet', ext: 'HTML', size: '8.5 KB', mtime: '2026-12-12 17:25:29', auto: false},
      {name: 'fleet_mission_report_20261011_103852.html', kind: 'Fleet', ext: 'HTML', size: '5.2 KB', mtime: '2026-10-11 10:38:52', auto: false},
      {name: 'mission_Test_Mintoring_20261010_121254.html', kind: 'Mission', ext: 'HTML', size: '1.9 KB', mtime: '2026-10-10 12:12:54', auto: false},
      {name: 'mission_Battery_Temperature_Monitoring_20260723_212703.html', kind: 'Mission', ext: 'HTML', size: '1.8 KB', mtime: '2026-07-23 21:27:03', auto: false},
      {name: 'mission_Battery_Temperature_Monitoring_20260717_233231.html', kind: 'Mission', ext: 'HTML', size: '1.5 KB', mtime: '2026-07-17 23:32:31', auto: false},
      {name: 'mission_Weekly_h_c_20260715_160517.html', kind: 'Mission', ext: 'HTML', size: '1.5 KB', mtime: '2026-07-15 16:05:17', auto: false},
      {name: 'fleet_mission_report_20260713_221818.html', kind: 'Fleet', ext: 'HTML', size: '3.0 KB', mtime: '2026-07-13 22:18:18', auto: false},
      {name: 'mission_TEST_20260712_233242.html', kind: 'Mission', ext: 'HTML', size: '1.5 KB', mtime: '2026-07-12 23:32:42', auto: false},
      {name: 'mission_test_20260712_232719.html', kind: 'Mission', ext: 'HTML', size: '1.6 KB', mtime: '2026-07-12 23:27:19', auto: false},
      {name: 'fleet_mission_report_20260712_232230.html', kind: 'Fleet', ext: 'HTML', size: '2.8 KB', mtime: '2026-07-12 23:22:30', auto: false},
      {name: 'mission_Weekly_h_c_20260626_120158.html', kind: 'Mission', ext: 'HTML', size: '1.5 KB', mtime: '2026-06-26 12:01:58', auto: false},
      {name: 'fleet_mission_report_20260622_115914.html', kind: 'Fleet', ext: 'HTML', size: '1.2 KB', mtime: '2026-06-22 11:59:14', auto: false},
      {name: 'mission_Clock_data_20260622_084347.html', kind: 'Mission', ext: 'HTML', size: '1.0 KB', mtime: '2026-06-22 08:43:47', auto: false},
      {name: 'mission_test_20260621_234850.html', kind: 'Mission', ext: 'HTML', size: '1.0 KB', mtime: '2026-06-21 23:48:50', auto: false},
      {name: 'fleet_mission_report_20260621_234813.html', kind: 'Fleet', ext: 'HTML', size: '1.6 KB', mtime: '2026-06-21 23:48:13', auto: false},
      {name: 'fleet_mission_report_20260621_234233.html', kind: 'Fleet', ext: 'HTML', size: '1.6 KB', mtime: '2026-06-21 23:42:33', auto: false},
      {name: 'anomaly_report_20251031_223820.html', kind: 'Anomaly', ext: 'HTML', size: '1.0 KB', mtime: '2025-10-31 22:38:20', auto: false},
      {name: 'test_report_20251013_155034.json', kind: 'Test', ext: 'JSON', size: '5.3 KB', mtime: '2025-10-13 15:50:34', auto: false},
      {name: 'auto_report_20250731_114126.csv', kind: 'Auto', ext: 'CSV', size: '2.0 KB', mtime: '2025-07-31 11:41:26', auto: true},
      {name: 'auto_report_20250731_114027.csv', kind: 'Auto', ext: 'CSV', size: '2.5 KB', mtime: '2025-07-31 11:40:27', auto: true},
      {name: 'auto_report_20250731_113913.csv', kind: 'Auto', ext: 'CSV', size: '2.5 KB', mtime: '2025-07-31 11:39:13', auto: true},
      {name: 'auto_report_20250731_113813.csv', kind: 'Auto', ext: 'CSV', size: '379 B', mtime: '2025-07-31 11:38:13', auto: true},
      {name: 'auto_report_20250731_113716.csv', kind: 'Auto', ext: 'CSV', size: '379 B', mtime: '2025-07-31 11:37:16', auto: true},
      {name: 'auto_report_20250731_113713.csv', kind: 'Auto', ext: 'CSV', size: '379 B', mtime: '2025-07-31 11:37:13', auto: true},
      {name: 'auto_report_20250731_113616.csv', kind: 'Auto', ext: 'CSV', size: '379 B', mtime: '2025-07-31 11:36:16', auto: true},
      {name: 'auto_report_20250731_113613.csv', kind: 'Auto', ext: 'CSV', size: '264 B', mtime: '2025-07-31 11:36:13', auto: true},
      {name: 'auto_report_20250731_113437.csv', kind: 'Auto', ext: 'CSV', size: '264 B', mtime: '2025-07-31 11:34:37', auto: true},
      {name: 'auto_report_20250731_113337.csv', kind: 'Auto', ext: 'CSV', size: '264 B', mtime: '2025-07-31 11:33:37', auto: true}
    ];
    const fileIcon = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M14.5 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V7.5L14.5 2z"/><polyline points="14 2 14 8 20 8"/></svg>`;
    const rows = files.map((f, i) => {
      const badgeClass = f.kind === 'Auto' ? 'auto' : f.kind === 'Fleet' ? 'fleet' : f.kind === 'Mission' ? 'mission' : '';
      return `<tr data-idx="${i}" class="${i === 0 ? 'selected' : ''}">
        <td><span class="reports-name">${fileIcon}<span>${f.name}</span></span></td>
        <td><span class="reports-badge ${badgeClass}">${f.kind}</span></td>
        <td class="reports-muted">${f.ext}</td>
        <td class="reports-muted">${f.size}</td>
        <td class="reports-muted reports-modified"><span class="reports-mtime">${f.mtime}</span><button type="button" class="reports-dl" title="Download" aria-label="Download"><svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" x2="12" y1="15" y2="3"/></svg></button></td>
      </tr>`;
    }).join('');
    const newest = files[0];
    const autoCount = files.filter(f => f.kind === 'Auto').length;
    return `
<div class="reports-explorer">
  <div class="reports-toolbar">
    <div class="reports-path"><strong>reports/</strong> · ${files.length} files</div>
    <div class="reports-toolbar-actions">
      <button type="button" class="qa-btn">Refresh</button>
      <button type="button" class="qa-btn">Open folder</button>
    </div>
  </div>
  <p class="reports-hint">Newest files first — including automatically generated Auto / Fleet / Mission reports.</p>
  <div class="reports-table-wrap">
    <table class="reports-table">
      <thead>
        <tr>
          <th>Name</th><th>Kind</th><th>Type</th><th>Size</th><th>Modified</th>
        </tr>
      </thead>
      <tbody>${rows}</tbody>
    </table>
  </div>
  <div class="reports-preview" id="reportsPreview">
    <div><strong>${newest ? newest.name : '—'}</strong></div>
    <div style="margin-top:6px">${newest ? (newest.kind + ' · ' + newest.ext + ' · ' + newest.size + ' · ' + newest.mtime) : 'No reports found'}</div>
    <div style="margin-top:6px">Auto reports in view: ${autoCount}</div>
  </div>
</div>`;
  }

  
console.log("ok")
