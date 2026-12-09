// Resource definitions: one place to add/rename endpoints and fields.
// f: fields {n:name, r:required, t:'n'|'d'|'t', o:options, ro:read-only}
// keys: identifying fields; auto: first key is DB-generated; st: allowed PATCH status values
window.SC = window.SC || {};
(() => {
  const enc = encodeURIComponent, BLD = ['Old Building', 'New Building'];
  const S = (...o) => o;
  SC.schema = [
    { n:'students', l:'Students', g:'People', path:'/students', keys:['usn'], f:[{n:'usn',r:1},{n:'fullName',r:1},{n:'email'},{n:'phoneNo'},{n:'department'},{n:'yearOfStudy',t:'n'}] },
    { n:'faculty', l:'Faculty', g:'People', path:'/faculty', keys:['facultyId'], auto:1, f:[{n:'facultyId'},{n:'fullName',r:1},{n:'email'},{n:'phoneNo'},{n:'department'},{n:'designation'}] },
    { n:'courses', l:'Courses', g:'Academics', path:'/courses', keys:['courseCode'], f:[{n:'courseCode',r:1},{n:'courseName',r:1},{n:'department'},{n:'credits',t:'n',r:1},{n:'facultyId',t:'n'}] },
    { n:'clubs', l:'Clubs', g:'Clubs', path:'/clubs', keys:['clubId'], auto:1, st:S('Active','Inactive'),
      f:[{n:'clubId'},{n:'clubName',r:1},{n:'clubCategory'},{n:'description'},{n:'facultyCoordinatorId',t:'n'},{n:'establishedDate',t:'d'},{n:'status',o:S('Active','Inactive')}] },
    { n:'members', l:'Memberships', g:'Clubs', path:'/club-memberships', keys:['clubId','usn'],
      item:r=>`/clubs/${enc(r.clubId)}/members/${enc(r.usn)}`, create:r=>`/clubs/${enc(r.clubId)}/members`, omitOnCreate:['clubId'],
      f:[{n:'clubId',t:'n',r:1},{n:'usn',r:1},{n:'role'},{n:'joinedDate',t:'d'},{n:'membershipStatus'},{n:'responsibilities'}] },
    { n:'mdet', l:'Membership details', g:'Clubs', path:'/club-memberships/details', view:1, src:'members' },
    { n:'classrooms', l:'Classrooms', g:'Resources', path:'/classrooms', keys:['buildingName','floorNumber','roomNumber'], st:S('Available','Unavailable','Maintenance'),
      f:[{n:'buildingName',o:BLD,r:1},{n:'floorNumber',t:'n',r:1},{n:'roomNumber',r:1},{n:'capacity',t:'n',r:1},{n:'roomType'},{n:'status',o:S('Available','Unavailable','Maintenance')},{n:'description'}] },
    { n:'equipment', l:'Equipment', g:'Resources', path:'/equipment', keys:['equipmentId'], auto:1, st:S('Available','In Use','Maintenance','Unavailable'),
      f:[{n:'equipmentId'},{n:'equipmentName',r:1},{n:'equipmentType'},{n:'buildingName',o:BLD,r:1},{n:'floorNumber',t:'n',r:1},{n:'roomNumber',r:1},{n:'status',o:S('Available','In Use','Maintenance','Unavailable')},{n:'description'}] },
    { n:'bookings', l:'Bookings', g:'Resources', path:'/bookings', keys:['bookingId'], auto:1, avail:1,
      f:[{n:'bookingId'},{n:'facultyId',t:'n'},{n:'clubId',t:'n'},{n:'usn'},{n:'resourceType',o:S('Classroom','Equipment'),r:1},{n:'buildingName',o:BLD},{n:'floorNumber',t:'n'},{n:'roomNumber'},{n:'equipmentId',t:'n'},{n:'bookingDate',t:'d',r:1},{n:'startTime',t:'t',r:1},{n:'endTime',t:'t',r:1},{n:'purpose'},{n:'bookingStatus',ro:1}] },
    { n:'bdet', l:'Booking details', g:'Resources', path:'/bookings/details', view:1, src:'bookings' },
    { n:'activities', l:'Activities', g:'Events', path:'/activities', keys:['activityId'], auto:1, st:S('Scheduled','Ongoing','Completed','Cancelled'),
      f:[{n:'activityId'},{n:'activityName',r:1},{n:'activityType'},{n:'description'},{n:'activityDate',t:'d',r:1},{n:'startTime',t:'t',r:1},{n:'endTime',t:'t',r:1},{n:'location'},{n:'status',o:S('Scheduled','Ongoing','Completed','Cancelled')},{n:'organizerUsn'}] }
  ];
  SC.availFields = [{n:'resourceType',o:['Classroom','Equipment'],r:1},{n:'buildingName',o:BLD},{n:'floorNumber',t:'n'},{n:'roomNumber'},{n:'equipmentId',t:'n'},{n:'date',t:'d',r:1},{n:'startTime',t:'t',r:1},{n:'endTime',t:'t',r:1}];
})();
