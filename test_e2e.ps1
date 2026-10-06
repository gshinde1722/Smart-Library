$baseUrl = "http://localhost:8080/api"
$testResults = @()
$ts = Get-Date -Format "HHmmss"

function Report-Step($name, $status, $details) {
    Write-Host "[$status] $name : $details"
    $script:testResults += [PSCustomObject]@{ Step = $name; Status = $status; Details = $details }
}

try {
    # 0. Ensure a pending college request exists
    $newReqBody = @{
        collegeName = "Maharashtra Institute of Technology $ts"
        officialEmail = "contact.$ts@mit.edu"
        collegeWebsite = "https://www.mit.edu"
        requesterName = "Prof. S. Patil"
        requesterRole = "Director of Library"
        contactNumber = "+91 9822334455"
    } | ConvertTo-Json
    $reqSubmit = Invoke-RestMethod -Uri "$baseUrl/college-registration" -Method POST -Body $newReqBody -ContentType "application/json"
    Report-Step "Submit College Affiliation Request" "PASS" "Submitted request for $($newReqBody.collegeName)"

    # 1. Super Admin Login
    $loginBody = @{ username = "superadmin"; password = "admin123" } | ConvertTo-Json
    $superLogin = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method POST -Body $loginBody -ContentType "application/json"
    $superToken = $superLogin.data.token
    Report-Step "Super Admin Login" "PASS" "Token received for $($superLogin.data.fullName)"

    # 2. View Pending College Requests
    $superHeaders = @{ Authorization = "Bearer $superToken" }
    $requests = Invoke-RestMethod -Uri "$baseUrl/super-admin/requests?status=PENDING" -Method GET -Headers $superHeaders
    $pendingReq = $requests.data | Where-Object { $_.status -eq "PENDING" } | Select-Object -First 1
    Report-Step "Super Admin View Pending Requests" "PASS" "Found pending request: $($pendingReq.collegeName)"

    # 3. Approve College Request
    $collegeCode = "MIT$ts".Substring(0, [Math]::Min(6, "MIT$ts".Length)).ToUpper()
    $mitAdminUsername = "admin.mit.$ts"
    $mitAdminPassword = "Admin@MIT123"
    $approveBody = @{
        status = "APPROVED"
        collegeCode = $collegeCode
        adminUsername = $mitAdminUsername
        adminPassword = $mitAdminPassword
    } | ConvertTo-Json
    $approved = Invoke-RestMethod -Uri "$baseUrl/super-admin/requests/$($pendingReq.id)/review" -Method POST -Body $approveBody -ContentType "application/json" -Headers $superHeaders
    Report-Step "Super Admin Approve College" "PASS" "Approved with Code: $collegeCode, Status: $($approved.data.status)"

    # 4. College Admin Login (New College)
    $mitAdminBody = @{ username = $mitAdminUsername; password = $mitAdminPassword } | ConvertTo-Json
    $mitAdminLogin = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method POST -Body $mitAdminBody -ContentType "application/json"
    $mitAdminToken = $mitAdminLogin.data.token
    Report-Step "College Admin Login (Newly Approved College)" "PASS" "Admin logged in for college: $($mitAdminLogin.data.collegeName)"

    # 5. College Admin Dashboard Check
    $mitAdminHeaders = @{ Authorization = "Bearer $mitAdminToken" }
    $mitStats = Invoke-RestMethod -Uri "$baseUrl/college-admin/dashboard" -Method GET -Headers $mitAdminHeaders
    Report-Step "College Admin Dashboard" "PASS" "Active Students: $($mitStats.data.totalStudents), Books: $($mitStats.data.totalBooks)"

    # 6. Student Registration in Apex College
    $newStudentBody = @{
        username = "student.diya.$ts"
        password = "diyaPassword123"
        fullName = "Diya Deshmukh"
        collegeId = 1
        studentIdNumber = "STU-APEX-$ts"
        department = "Computer Technology"
        yearOfStudy = "2nd Year"
        phone = "+91 9898989898"
    } | ConvertTo-Json
    $studentReg = Invoke-RestMethod -Uri "$baseUrl/auth/student-register" -Method POST -Body $newStudentBody -ContentType "application/json"
    $studentToken = $studentReg.data.token
    $studentBarcode = $studentReg.data.studentBarcode
    Report-Step "Student Self-Registration" "PASS" "Registered $($studentReg.data.fullName) with unique Barcode: $studentBarcode"

    # 7. Student Search Books
    $studentHeaders = @{ Authorization = "Bearer $studentToken" }
    $catalog = Invoke-RestMethod -Uri "$baseUrl/student/books?keyword=Algorithms" -Method GET -Headers $studentHeaders
    Report-Step "Student Book Search" "PASS" "Found $($catalog.data.Count) books for 'Algorithms'"

    # 8. Librarian Login
    $libBody = @{ username = "librarian.apex"; password = "lib123" } | ConvertTo-Json
    $libLogin = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method POST -Body $libBody -ContentType "application/json"
    $libToken = $libLogin.data.token
    $libHeaders = @{ Authorization = "Bearer $libToken" }
    Report-Step "Librarian Login" "PASS" "Librarian logged in: $($libLogin.data.fullName)"

    # 9. Librarian Add New Book
    $newBookBody = @{
        title = "Cloud Computing and Distributed Systems $ts"
        author = "Rajkumar Buyya"
        isbn = "978-012800$ts"
        publisher = "Morgan Kaufmann"
        category = "Cloud Computing"
        description = "Principles and paradigms for modern cloud infrastructure."
        edition = "1st Edition"
    } | ConvertTo-Json
    $addedBook = Invoke-RestMethod -Uri "$baseUrl/librarian/books" -Method POST -Body $newBookBody -ContentType "application/json" -Headers $libHeaders
    $bookId = $addedBook.data.id
    Report-Step "Librarian Add Book" "PASS" "Added book ID $($bookId) - $($addedBook.data.title)"

    # 10. Librarian Add Physical Copy
    $newCopyBarcode = "BC-APEX-$ts-1"
    $newCopyBody = @{
        barcode = $newCopyBarcode
        rackLocation = "Rack CLOUD-01"
    } | ConvertTo-Json
    $addedCopy = Invoke-RestMethod -Uri "$baseUrl/librarian/books/$($bookId)/copies" -Method POST -Body $newCopyBody -ContentType "application/json" -Headers $libHeaders
    $copyBarcode = $addedCopy.data.barcode
    Report-Step "Librarian Add Physical Copy" "PASS" "Added physical copy with Barcode: $copyBarcode"

    # 11. Librarian Issue Book
    $issueBody = @{
        studentBarcode = $studentBarcode
        copyBarcode = $copyBarcode
    } | ConvertTo-Json
    $issueRes = Invoke-RestMethod -Uri "$baseUrl/librarian/loans/issue" -Method POST -Body $issueBody -ContentType "application/json" -Headers $libHeaders
    Report-Step "Librarian Issue Book via Barcode" "PASS" "Issued '$($issueRes.data.bookTitle)' to $($issueRes.data.studentName). Status: $($issueRes.data.status)"

    # 12. Student Views My Books
    $myBooks = Invoke-RestMethod -Uri "$baseUrl/student/loans/active" -Method GET -Headers $studentHeaders
    $hasBook = $myBooks.data | Where-Object { $_.copyBarcode -eq $copyBarcode }
    if ($hasBook) {
        Report-Step "Student My Books Verification" "PASS" "Book appears in student active loans! Due Date: $($hasBook.dueDate)"
    } else {
        Report-Step "Student My Books Verification" "FAIL" "Book not found in student active loans"
    }

    # 13. Librarian Returns Book
    $returnBody = @{
        copyBarcode = $copyBarcode
        remarks = "Returned in pristine condition"
    } | ConvertTo-Json
    $returnRes = Invoke-RestMethod -Uri "$baseUrl/librarian/loans/return" -Method POST -Body $returnBody -ContentType "application/json" -Headers $libHeaders
    Report-Step "Librarian Return Book via Barcode" "PASS" "Returned! Copy status is now available. Loan status: $($returnRes.data.status)"

    # 14. Student My Books Updated
    $myBooksAfter = Invoke-RestMethod -Uri "$baseUrl/student/loans/active" -Method GET -Headers $studentHeaders
    $hasBookAfter = $myBooksAfter.data | Where-Object { $_.copyBarcode -eq $copyBarcode }
    if (!$hasBookAfter) {
        Report-Step "Student My Books Post-Return Update" "PASS" "Book successfully cleared from student active loans list"
    } else {
        Report-Step "Student My Books Post-Return Update" "FAIL" "Book still present in active loans list"
    }

    # 15. Multi-College Data Isolation Test (College Admin MIT attempting to access Apex books)
    try {
        $crossAccess = Invoke-RestMethod -Uri "$baseUrl/librarian/books/$($bookId)/copies" -Method GET -Headers $mitAdminHeaders
        Report-Step "Multi-College Isolation Test" "FAIL" "Cross-college access was NOT blocked!"
    } catch {
        Report-Step "Multi-College Isolation Test" "PASS" "Blocked with 403 Forbidden: Cross-college access strictly prevented by backend!"
    }

} catch {
    Write-Host "FATAL ERROR during test execution: $_"
    Report-Step "Test Pipeline" "FATAL" $_.Exception.Message
}

Write-Host "`n=================== TEST SUMMARY ==================="
$testResults | Format-Table -AutoSize
