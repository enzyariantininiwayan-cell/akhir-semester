// ============================================================
// SPK SAW — Console Keputusan | PT. Maju Bersama
// app.js
// ============================================================

let kriteria = [
  { kode:'C1', nama:'Produktivitas Kerja', bobot:0.30, tipe:'benefit' },
  { kode:'C2', nama:'Kedisiplinan',        bobot:0.25, tipe:'benefit' },
  { kode:'C3', nama:'Kemampuan Teamwork',  bobot:0.20, tipe:'benefit' },
  { kode:'C4', nama:'Inisiatif & Inovasi', bobot:0.15, tipe:'benefit' },
  { kode:'C5', nama:'Tingkat Absensi',     bobot:0.10, tipe:'cost' }
];

let alternatif = [
  { kode:'A1', nama:'Andi Pratama', nilai:[85,90,80,75,3] },
  { kode:'A2', nama:'Budi Santoso', nilai:[78,85,88,80,5] },
  { kode:'A3', nama:'Citra Dewi',   nilai:[90,80,85,90,2] },
  { kode:'A4', nama:'Dewi Rahayu',  nilai:[70,75,78,70,4] },
  { kode:'A5', nama:'Eko Wahyudi',  nilai:[88,88,82,85,1] }
];

let lastHasil = null;

// Palet warna modern & premium untuk Donut Chart (indigo, sky blue, emerald, amber, pink, violet)
const DONUT_COLORS = ['#4f46e5','#0ea5e9','#10b981','#f59e0b','#ec4899','#8b5cf6'];

// ---------- NAVIGASI ANTAR SECTION ----------
function goSection(btn){
  document.querySelectorAll('.nav-btn').forEach(b=>b.classList.remove('active'));
  document.querySelectorAll('.section').forEach(s=>s.classList.remove('active'));
  btn.classList.add('active');
  document.getElementById(btn.dataset.sec).classList.add('active');
}

// ---------- KRITERIA ----------
function renderKriteria(){
  document.getElementById('tbodyKriteria').innerHTML = kriteria.map((k,i)=>`
    <tr>
      <td class="mono"><strong>${k.kode}</strong></td>
      <td><input type="text" value="${k.nama}" onchange="kriteria[${i}].nama=this.value"></td>
      <td><input type="number" min="0" max="100" value="${Math.round(k.bobot*100)}" onchange="kriteria[${i}].bobot=(parseFloat(this.value)||0)/100; renderAll()">%</td>
      <td>
        <select onchange="kriteria[${i}].tipe=this.value; renderAll()">
          <option value="benefit" ${k.tipe==='benefit'?'selected':''}>Benefit</option>
          <option value="cost" ${k.tipe==='cost'?'selected':''}>Cost</option>
        </select>
      </td>
      <td>${kriteria.length>2?`<button class="icon-btn" onclick="hapusKriteria(${i})">✕</button>`:''}</td>
    </tr>`).join('');

  const total = kriteria.reduce((s,k)=>s+k.bobot,0);
  const pct = Math.round(total*1000)/10;
  document.getElementById('weightNote').textContent =
    `Total bobot saat ini: ${pct}% ${Math.abs(total-1)<0.001 ? '(sudah pas 100%)' : '(harus 100%)'}`;
}

function tambahKriteria(){
  const n = kriteria.length+1;
  kriteria.push({kode:'C'+n, nama:'Kriteria Baru', bobot:0, tipe:'benefit'});
  alternatif.forEach(a=>a.nilai.push(0));
  renderAll();
}

function hapusKriteria(i){
  kriteria.splice(i,1);
  alternatif.forEach(a=>a.nilai.splice(i,1));
  renderAll();
}

// ---------- ALTERNATIF ----------
function renderAlternatif(){
  document.getElementById('tbodyAlternatif').innerHTML = alternatif.map((a,i)=>`
    <tr>
      <td class="mono"><strong>${a.kode}</strong></td>
      <td><input type="text" value="${a.nama}" onchange="alternatif[${i}].nama=this.value; renderAll()"></td>
      <td>${alternatif.length>2?`<button class="icon-btn" onclick="hapusAlternatif(${i})">✕</button>`:''}</td>
    </tr>`).join('');
}

function tambahAlternatif(){
  const n = alternatif.length+1;
  alternatif.push({kode:'A'+n, nama:'Kandidat Baru', nilai:kriteria.map(()=>0)});
  renderAll();
}

function hapusAlternatif(i){
  alternatif.splice(i,1);
  renderAll();
}

// ---------- PENILAIAN ----------
function renderPenilaian(){
  document.getElementById('theadPenilaian').innerHTML = `<th>Kode</th><th>Nama</th>` +
    kriteria.map(k=>`<th>${k.kode} <span class="badge ${k.tipe}">${k.tipe}</span></th>`).join('');

  document.getElementById('tbodyPenilaian').innerHTML = alternatif.map((a,ai)=>`
    <tr>
      <td class="mono"><strong>${a.kode}</strong></td>
      <td>${a.nama}</td>
      ${a.nilai.map((v,ci)=>`<td><input type="number" value="${v}" onchange="alternatif[${ai}].nilai[${ci}]=parseFloat(this.value)||0"></td>`).join('')}
    </tr>`).join('');
}

// ---------- PERHITUNGAN SAW ----------
function hitungSAW(){
  const limit = kriteria.map((k,ci)=>{
    const col = alternatif.map(a=>a.nilai[ci]);
    return { max: Math.max(...col), min: Math.min(...col) };
  });

  const matriksR = alternatif.map(a=>({
    kode:a.kode, nama:a.nama,
    nilai: a.nilai.map((v,ci)=> kriteria[ci].tipe==='benefit'
      ? (limit[ci].max!==0 ? v/limit[ci].max : 0)
      : (v!==0 ? limit[ci].min/v : 0))
  }));

  document.getElementById('theadNorm').innerHTML =
    `<th>Kode</th><th>Nama</th>` + kriteria.map(k=>`<th>${k.kode}</th>`).join('');

  document.getElementById('tbodyNorm').innerHTML = matriksR.map(r=>`
    <tr>
      <td class="mono"><strong>${r.kode}</strong></td><td>${r.nama}</td>
      ${r.nilai.map(v=>`<td class="mono">${v.toFixed(3)}</td>`).join('')}
    </tr>`).join('');

  let hasil = matriksR.map(r=>({
    kode:r.kode, nama:r.nama,
    skor: r.nilai.reduce((s,v,ci)=>s+v*kriteria[ci].bobot,0)
  }));
  hasil.sort((a,b)=>b.skor-a.skor);
  lastHasil = hasil;

  document.getElementById('rankingOutput').innerHTML = hasil.map((h,i)=>`
    <div class="rank-card ${i===0?'first':''}">
      <div class="rank-no">#${i+1}</div>
      <div class="rank-body">
        <div class="rank-name">${h.nama} <span style="color:var(--ink-dim); font-weight:500;">(${h.kode})</span></div>
        <div class="rank-tag">${i===0?'Direkomendasikan sebagai karyawan terbaik':'Kandidat alternatif'}</div>
      </div>
      <div class="rank-score mono">${h.skor.toFixed(3)}</div>
    </div>`).join('');

  renderDashboard();
  renderLaporan();
  document.querySelector('[data-sec="sec-hitung"]').click();
}

// ---------- DASHBOARD (gauge, bar chart, donut) ----------
function renderDashboard(){
  document.getElementById('statKriteria').textContent = kriteria.length;
  document.getElementById('statAlternatif').textContent = alternatif.length;

  const total = kriteria.reduce((s,k)=>s+k.bobot,0);
  const pct = Math.max(0, Math.min(100, Math.round(total*100)));
  const circumference = 150.8;
  const offset = circumference * (1 - pct/100);
  const fill = document.getElementById('gaugeFill');
  if(fill) {
    fill.setAttribute('stroke-dashoffset', offset);
    fill.classList.toggle('ok', Math.abs(total-1)<0.001);
  }
  document.getElementById('gaugeText').textContent = pct+'%';
  document.getElementById('statBobotWord').textContent =
    Math.abs(total-1)<0.001 ? 'Siap dihitung' : 'Belum 100%';

  document.getElementById('statTerbaik').textContent = lastHasil ? `${lastHasil[0].nama}` : '—';

  const chart = document.getElementById('dashBarChart');
  if(!lastHasil){
    chart.innerHTML = `<div class="empty">Belum ada data. Jalankan perhitungan pada menu "Perhitungan SAW".</div>`;
  } else {
    const max = lastHasil[0].skor || 1;
    chart.innerHTML = lastHasil.map(h=>`
      <div class="bar-row">
        <div class="bar-label"><b>${h.nama}</b><span>${h.kode}</span></div>
        <div class="bar-track"><div class="bar-fill" style="width:${(h.skor/max*100).toFixed(1)}%"><span>${h.skor.toFixed(3)}</span></div></div>
      </div>`).join('');
  }

  const total2 = kriteria.reduce((s,k)=>s+k.bobot,0) || 1;
  let acc = 0;
  const gradientParts = kriteria.map((k,i)=>{
    const start = acc/total2*360;
    acc += k.bobot;
    const end = acc/total2*360;
    return `${DONUT_COLORS[i % DONUT_COLORS.length]} ${start}deg ${end}deg`;
  });
  document.getElementById('donutChart').style.background = `conic-gradient(${gradientParts.join(',')})`;
  document.getElementById('donutLegend').innerHTML = kriteria.map((k,i)=>`
    <div><span class="dot" style="background:${DONUT_COLORS[i % DONUT_COLORS.length]}"></span>${k.kode} — ${k.nama} <span class="mono" style="color:var(--ink-dim)">(${Math.round(k.bobot*100)}%)</span></div>`).join('');
}

// ---------- LAPORAN ----------
function renderLaporan(){
  const tbody = document.getElementById('tbodyLaporan');
  if(!lastHasil){
    tbody.innerHTML = `<tr><td colspan="5" style="color:#888;text-align:center;padding:20px;">Jalankan perhitungan SAW terlebih dahulu.</td></tr>`;
    return;
  }
  tbody.innerHTML = lastHasil.map((h,i)=>`
    <tr>
      <td>${i+1}</td><td>${h.kode}</td><td>${h.nama}</td><td>${h.skor.toFixed(3)}</td>
      <td>${i===0?'Karyawan Terbaik':'Kandidat Alternatif'}</td>
    </tr>`).join('');
}

// ---------- RENDER ALL ----------
function renderAll(){
  renderKriteria();
  renderAlternatif();
  renderPenilaian();
  renderDashboard();
}

renderAll();