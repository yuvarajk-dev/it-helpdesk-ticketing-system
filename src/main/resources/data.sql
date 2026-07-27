-- Sample seed data for IT Helpdesk Ticketing System
-- These tickets demonstrate the application features for portfolio demos

INSERT INTO tickets (ticket_number, title, description, category, priority, status, assigned_engineer, created_at, updated_at)
VALUES ('HD-0001', 'Laptop not booting after Windows update', 'User reports that their Dell Latitude 5520 is stuck on a blue screen after the latest Windows update was installed overnight. Restarting does not help.', 'HARDWARE', 'HIGH', 'OPEN', 'Ravi Kumar', DATEADD('DAY', -5, CURRENT_TIMESTAMP), DATEADD('DAY', -5, CURRENT_TIMESTAMP));

INSERT INTO tickets (ticket_number, title, description, category, priority, status, assigned_engineer, created_at, updated_at)
VALUES ('HD-0002', 'Cannot connect to office Wi-Fi network', 'Multiple users in the 3rd floor marketing department are unable to connect to the CorpNet-5G wireless network since this morning. Wired connections work fine.', 'NETWORK', 'HIGH', 'IN_PROGRESS', 'Priya Sharma', DATEADD('DAY', -3, CURRENT_TIMESTAMP), DATEADD('DAY', -1, CURRENT_TIMESTAMP));

INSERT INTO tickets (ticket_number, title, description, category, priority, status, assigned_engineer, created_at, updated_at)
VALUES ('HD-0003', 'Microsoft Outlook keeps crashing on startup', 'Outlook 365 crashes immediately after launching with an error about add-ins. User needs email access urgently for client communications today.', 'SOFTWARE', 'HIGH', 'IN_PROGRESS', 'Ankit Verma', DATEADD('DAY', -2, CURRENT_TIMESTAMP), DATEADD('HOUR', -6, CURRENT_TIMESTAMP));

INSERT INTO tickets (ticket_number, title, description, category, priority, status, assigned_engineer, created_at, updated_at)
VALUES ('HD-0004', 'Request for new monitor setup with dual display', 'New employee in the design team needs a dual monitor setup configured at workstation D-14. Two 27-inch monitors have already been delivered to IT storage.', 'HARDWARE', 'LOW', 'RESOLVED', 'Sneha Patel', DATEADD('DAY', -7, CURRENT_TIMESTAMP), DATEADD('DAY', -6, CURRENT_TIMESTAMP));

INSERT INTO tickets (ticket_number, title, description, category, priority, status, assigned_engineer, created_at, updated_at)
VALUES ('HD-0005', 'Printer on 2nd floor showing offline constantly', 'The HP LaserJet Pro MFP in the 2nd floor conference room shows as offline in the print queue for all users. Power cycling the printer did not resolve the issue.', 'PRINTER', 'MEDIUM', 'OPEN', 'Ravi Kumar', DATEADD('DAY', -1, CURRENT_TIMESTAMP), DATEADD('DAY', -1, CURRENT_TIMESTAMP));

INSERT INTO tickets (ticket_number, title, description, category, priority, status, assigned_engineer, created_at, updated_at)
VALUES ('HD-0006', 'Windows 11 upgrade request for development team', 'The development team of 8 members needs their workstations upgraded from Windows 10 to Windows 11 for compatibility with the new IDE requirements.', 'OPERATING_SYSTEM', 'MEDIUM', 'OPEN', 'Ankit Verma', DATEADD('DAY', -4, CURRENT_TIMESTAMP), DATEADD('DAY', -4, CURRENT_TIMESTAMP));

INSERT INTO tickets (ticket_number, title, description, category, priority, status, assigned_engineer, created_at, updated_at)
VALUES ('HD-0007', 'Suspicious phishing email reported by finance team', 'Finance department received an email appearing to be from the CEO requesting urgent wire transfer. Email headers look suspicious and may be a spear-phishing attempt.', 'SECURITY', 'HIGH', 'IN_PROGRESS', 'Priya Sharma', DATEADD('HOUR', -12, CURRENT_TIMESTAMP), DATEADD('HOUR', -2, CURRENT_TIMESTAMP));

INSERT INTO tickets (ticket_number, title, description, category, priority, status, assigned_engineer, created_at, updated_at)
VALUES ('HD-0008', 'Email distribution list not delivering to all members', 'The all-hands@company.com distribution list is missing 15 new employees added last month. They are not receiving company-wide announcements.', 'EMAIL', 'MEDIUM', 'RESOLVED', 'Sneha Patel', DATEADD('DAY', -10, CURRENT_TIMESTAMP), DATEADD('DAY', -8, CURRENT_TIMESTAMP));

INSERT INTO tickets (ticket_number, title, description, category, priority, status, assigned_engineer, created_at, updated_at)
VALUES ('HD-0009', 'VPN connection drops every 30 minutes for remote workers', 'Several remote employees report that the GlobalProtect VPN disconnects approximately every 30 minutes, requiring manual reconnection each time.', 'NETWORK', 'MEDIUM', 'OPEN', 'Ravi Kumar', DATEADD('HOUR', -8, CURRENT_TIMESTAMP), DATEADD('HOUR', -8, CURRENT_TIMESTAMP));

INSERT INTO tickets (ticket_number, title, description, category, priority, status, assigned_engineer, created_at, updated_at)
VALUES ('HD-0010', 'New software license installation for Adobe Creative Suite', 'Marketing team requires Adobe Creative Cloud licenses installed on 5 workstations. Licenses have been procured and activation keys are available with IT procurement.', 'SOFTWARE', 'LOW', 'RESOLVED', 'Ankit Verma', DATEADD('DAY', -14, CURRENT_TIMESTAMP), DATEADD('DAY', -12, CURRENT_TIMESTAMP));
