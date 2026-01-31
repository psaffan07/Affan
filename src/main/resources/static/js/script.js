
      // Sidebar Toggle
      document
        .getElementById("sidebarToggle")
        .addEventListener("click", function () {
          document.getElementById("sidebar").classList.toggle("active");
        });
		function editPatient(id, name, age, gender, email, contactNumber, address, password) {
		    document.getElementById("patientModalTitle").innerText = "Edit Patient";
		    document.getElementById("patientSubmitBtn").innerText = "Update Patient";
		    
		    // Fill the fields
		    document.getElementById("p-id").value = id;
		    document.getElementById("p-name").value = name;
		    document.getElementById("p-age").value = age;
		    document.getElementById("p-gender").value = gender;
		    document.getElementById("p-email").value = email;
		    
		    // FIX: Match the ID in your HTML (you have 'p-contact', not 'p-contactNumber')
		    document.getElementById("p-contact").value = contactNumber; 
		    
		    document.getElementById("p-address").value = address;
		    document.getElementById("p-password").value = password;

		    // Change the form action to hit your update endpoint
		    const form = document.getElementById("patientForm");
		    form.action = "/admin/update/" + id; 

		    new bootstrap.Modal(document.getElementById("patientModal")).show();
		}

		// Call this function on your "Register Patient" button to reset the form
		function preparePatientModal() {
		    document.getElementById("patientModalTitle").innerText = "Register Patient";
		    document.getElementById("patientSubmitBtn").innerText = "Save Patient";
		    document.getElementById("patientForm").action = "/admin/patients/save";
		    document.getElementById("patientForm").reset();
		    document.getElementById("p-id").value = "";
		}

	  function editDoctor(id, name, specialization, contact, email, availability, password) {
	      document.getElementById("doctorModalTitle").innerText = "Edit Doctor";
	      document.getElementById("doctorSubmitBtn").innerText = "Update Doctor";

	      // Matching the IDs exactly as they appear in the HTML modal
	      document.getElementById("d-id").value = id;
	      document.getElementById("d-name").value = name;
	      document.getElementById("d-specialization").value = specialization; // Fixed ID
	      document.getElementById("d-contact").value = contact;
	      document.getElementById("d-email").value = email;
	      document.getElementById("d-availability").value = availability; // Fixed ID
	      document.getElementById("d-password").value = password;

	      new bootstrap.Modal(document.getElementById("doctorModal")).show();
	  }
      // Doctor Management Functions
      function prepareDoctorModal() {
        document.getElementById("doctorForm").reset();
        document.getElementById("d-id").value = "";
        document.getElementById("doctorModalTitle").innerText =
          "Register Doctor";
        document.getElementById("doctorSubmitBtn").innerText = "Save Doctor";
      }

	 
      function prepareAppointmentModal() {
        document.getElementById("appointmentForm").reset();
        document.getElementById("a-id").value = "";
        document.getElementById("appointmentModalTitle").innerText =
          "Book Appointment";
        document.getElementById("appointmentSubmitBtn").innerText =
          "Save Appointment";
      }

      function editAppointment(id, pId, dId, date, slot, status) {
        document.getElementById("appointmentModalTitle").innerText =
          "Edit Appointment";
        document.getElementById("appointmentSubmitBtn").innerText =
          "Update Appointment";
        document.getElementById("a-id").value = id;
        document.getElementById("a-patient").value = pId;
        document.getElementById("a-doctor").value = dId;
        document.getElementById("a-date").value = date;
        document.getElementById("a-slot").value = slot;
        document.getElementById("a-status").value = status;
        new bootstrap.Modal(document.getElementById("appointmentModal")).show();
      }
	  
	  