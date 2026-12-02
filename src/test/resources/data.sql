insert into employees (employee_code, full_name, email, department, designation, joining_date)
values ('EMP-PREVIEW-ADMIN', 'Preview Admin', 'admin.preview@example.test', 'Operations', 'Administrator', current_date);

insert into employees (employee_code, full_name, email, department, designation, joining_date)
values ('EMP-PREVIEW-MGR', 'Preview Manager', 'manager.preview@example.test', 'Engineering', 'Engineering Manager', current_date);

insert into employees (employee_code, full_name, email, department, designation, joining_date, manager_id)
select 'EMP-PREVIEW-001', 'Aarav Sharma', 'aarav.preview@example.test', 'Engineering', 'Developer', current_date, id
from employees where employee_code = 'EMP-PREVIEW-MGR';

insert into employees (employee_code, full_name, email, department, designation, joining_date, manager_id)
select 'EMP-PREVIEW-002', 'Maya Patel', 'maya.preview@example.test', 'Engineering', 'Analyst', current_date, id
from employees where employee_code = 'EMP-PREVIEW-MGR';

insert into users (employee_id, username, password_hash, role)
select id, 'admin', 'admin123', 'ADMIN' from employees where employee_code = 'EMP-PREVIEW-ADMIN';

insert into users (employee_id, username, password_hash, role)
select id, 'preview-manager', 'manager123', 'MANAGER' from employees where employee_code = 'EMP-PREVIEW-MGR';

insert into users (employee_id, username, password_hash, role)
select id, 'aarav', 'employee123', 'EMPLOYEE' from employees where employee_code = 'EMP-PREVIEW-001';

insert into users (employee_id, username, password_hash, role)
select id, 'maya', 'employee123', 'EMPLOYEE' from employees where employee_code = 'EMP-PREVIEW-002';

insert into departments (name, description, active) values ('Engineering', 'Product and engineering', true);
insert into departments (name, description, active) values ('Operations', 'Business operations', true);

insert into leave_types (name, description, max_days, active) values ('Casual', 'Personal time off', 12, true);
insert into leave_types (name, description, max_days, active) values ('Sick', 'Medical leave', 10, true);
insert into leave_types (name, description, max_days, active) values ('Earned', 'Earned annual leave', 20, true);

insert into leave_requests (employee_id, leave_type_id, start_date, end_date, reason, status, applied_at)
select employee.id, leave_type.id, current_date + 1, current_date + 2, 'Personal appointment', 'PENDING', current_timestamp
from employees employee, leave_types leave_type
where employee.employee_code = 'EMP-PREVIEW-001' and leave_type.name = 'Casual';

insert into leave_requests (employee_id, leave_type_id, start_date, end_date, reason, status, applied_at)
select employee.id, leave_type.id, current_date + 3, current_date + 4, 'Medical appointment', 'APPROVED', current_timestamp
from employees employee, leave_types leave_type
where employee.employee_code = 'EMP-PREVIEW-002' and leave_type.name = 'Sick';
