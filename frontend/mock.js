// Offline demo backend with the same behaviour contract as the real API (data kept in memory).
window.SC = window.SC || {};
SC.mock = (() => {
  const DB = {
    students:[{usn:'DEMO000001',fullName:'Aarav Sharma',email:'aarav@example.com',phoneNo:'9876543210',department:'Computer Science',yearOfStudy:2}],
    faculty:[{facultyId:1,fullName:'Dr. Rao',email:'rao@example.com',phoneNo:'9000000000',department:'CS',designation:'Professor'}],
    clubs:[{clubId:1,clubName:'Coding Club',clubCategory:'Tech',description:'',facultyCoordinatorId:1,establishedDate:'2020-01-01',status:'Active'}],
    members:[],courses:[],equipment:[],activities:[],bookings:[],
    classrooms:[{buildingName:'Old Building',floorNumber:1,roomNumber:'101',capacity:60,roomType:'Lecture',status:'Available',description:''}]
  };
  const fail = (c, m) => { throw new Error(`${c}: ${m}`); };
  const lab = s => s.replace(/([A-Z])/g,' $1').toLowerCase();
  const same = (r, a, b) => r.keys.every(k => String(a[k]) === String(b[k]));
  const wait = () => new Promise(x => setTimeout(x, 50));
  async function avail(q) {
    await wait();
    const hit = DB.bookings.some(b => b.bookingDate === q.date && b.resourceType === q.resourceType && b.bookingStatus !== 'Rejected' &&
      (q.resourceType === 'Equipment' ? String(b.equipmentId) === String(q.equipmentId)
        : b.roomNumber === q.roomNumber && b.buildingName === q.buildingName && String(b.floorNumber) === String(q.floorNumber)) &&
      b.startTime < q.endTime && q.startTime < b.endTime);
    return { available: !hit };
  }
  async function run(op, r, row, extra) {
    await wait();
    const t = DB[r.view ? r.src : r.n];
    if (op === 'list') return JSON.parse(JSON.stringify(t));
    if (op === 'create') {
      const o = { ...row };
      r.f.forEach(f => { if (f.r && o[f.n] == null && !(r.auto && r.keys[0] === f.n)) fail('INVALID_INPUT', `${lab(f.n)} is required.`); });
      if (r.auto) o[r.keys[0]] = t.reduce((m, x) => Math.max(m, x[r.keys[0]]), 0) + 1;
      else if (t.some(x => same(r, x, o))) fail('CONFLICT', 'Record already exists.');
      if (r.n === 'bookings') {
        o.bookingStatus = 'Pending';
        if (o.startTime >= o.endTime) fail('INVALID_INPUT', 'endTime must be later than startTime.');
        if (!(await avail({ ...o, date: o.bookingDate })).available) fail('CONFLICT', 'Booking overlaps an existing booking.');
      }
      if (r.n === 'clubs' && !o.status) o.status = 'Active';
      t.push(o); return o;
    }
    const i = t.findIndex(x => same(r, x, row));
    if (i < 0) fail('NOT_FOUND', 'Record not found.');
    if (op === 'update') return (t[i] = { ...t[i], ...row });
    if (op === 'status') return (t[i].status = extra, t[i]);
    if (op === 'delete') { t.splice(i, 1); return null; }
  }
  return { run, avail };
})();
