# API verification

Replace `https://YOURNAME.awardspace.net/api` with the deployed API URL. Every example uses the required form POST fields. Save job IDs from submit responses for later commands.

```sh
# Both configured users log in successfully
curl -i -X POST -d 'username=requester1&password=Requester%40123' https://YOURNAME.awardspace.net/api/login.php
curl -i -X POST -d 'username=operator1&password=Operator%40123' https://YOURNAME.awardspace.net/api/login.php

# Invalid credentials return HTTP 401
curl -i -X POST -d 'username=requester1&password=wrong' https://YOURNAME.awardspace.net/api/login.php

# Submit a sample PDF (requester)
curl -i -F 'username=requester1' -F 'password=Requester@123' -F 'document_title=Sample' -F 'page_count=2' -F 'copies=1' -F 'print_mode=black_and_white' -F 'pdf=@sample.pdf;type=application/pdf' https://YOURNAME.awardspace.net/api/submit_request.php

# Check requester active list and operator active list
curl -i -X POST -d 'username=requester1&password=Requester%40123' https://YOURNAME.awardspace.net/api/list_requests.php
curl -i -X POST -d 'username=operator1&password=Operator%40123' https://YOURNAME.awardspace.net/api/list_requests.php

# Create a second requester so ownership checks can be exercised
curl -i -X POST -d 'username=operator1&password=Operator%40123&full_name=Other%20Requester&new_username=otherrequester&new_password=OtherPass1' https://YOURNAME.awardspace.net/api/register_requester.php

# Requester cannot mark a job Ready: HTTP 403 (use an active request ID)
curl -i -X POST -d 'username=requester1&password=Requester%40123&request_id=1&status=ready' https://YOURNAME.awardspace.net/api/update_status.php

# Operator cannot jump directly from pending to ready: HTTP 400
curl -i -X POST -d 'username=operator1&password=Operator%40123&request_id=1&status=ready' https://YOURNAME.awardspace.net/api/update_status.php

# Requester ownership checks: use the second requester's credentials against request_id=1
# (which belongs to requester1) for both calls; expect HTTP 403.
curl -i -X POST -d 'username=otherrequester&password=OtherPass1&request_id=1' https://YOURNAME.awardspace.net/api/edit_request.php
curl -i -X POST -d 'username=otherrequester&password=OtherPass1&request_id=1' https://YOURNAME.awardspace.net/api/get_file.php

# Operator can download any PDF; requester can download their own (response is PDF bytes)
curl -i -X POST -d 'username=operator1&password=Operator%40123&request_id=1' https://YOURNAME.awardspace.net/api/get_file.php -o operator.pdf
curl -i -X POST -d 'username=requester1&password=Requester%40123&request_id=1' https://YOURNAME.awardspace.net/api/get_file.php -o requester.pdf

# Cancel own pending job, then show it hidden from active list and retained in operator history
curl -i -X POST -d 'username=requester1&password=Requester%40123&request_id=1' https://YOURNAME.awardspace.net/api/cancel_request.php
curl -i -X POST -d 'username=requester1&password=Requester%40123' https://YOURNAME.awardspace.net/api/list_requests.php
curl -i -X POST -d 'username=operator1&password=Operator%40123' https://YOURNAME.awardspace.net/api/list_history.php
# The history response keeps the request_id, file_path, deleted_at, and status display "Cancelled".
# The operator get_file command above also remains valid for cancelled jobs.
```

An edit attempt without all multipart form fields fails validation (400); to explicitly verify foreign ownership, send a valid multipart edit form with a different requester's credentials and fields, and expect 403.

## Demo screenshot checklist

- Requester login and requester dashboard showing only Submit new job and My jobs.
- Request form with selected PDF name, both print modes, and validation message.
- Requester job detail with pending status, Edit and Cancel; show cancel confirmation.
- Operator dashboard showing Active jobs, Cancelled history, Register staff requester.
- Operator detail showing Open PDF and Start printing, followed by Mark as Ready.
- Cancelled history showing Cancelled, requester name, and cancelled date.
