GROUP COMPONENT
Students are expected to work in self-organising group (3-5 students) towards the group
component, integrating their individual microservices into a single application. Group
preferences and allocation will be announced after the submission deadline for the individual
component. This component includes the joint application development, reflective account and
the group demonstration.
Application Development
For the group component, students will collaboratively design and develop a modular front-
end web application that consumes the microservices made for the individual component.
Each group member will be responsible for developing a front-end module that interacts with
their individual microservices and presents its data within front-end UI. The integrated web
application should provide a user-friendly dashboard that visualises data collected from
microservices, with each dashboard module representing a different local authority (e.g.,
NorthEast England, NorthWest England, East Midlands, West Midlands, SouthEast England,
etc.).
The developed solution must fulfil the following functionalities:
- User authentication and authorisation – Secure user authentication and authorisation
must be implemented for the web application. This must include the creation of new
user accounts, and password change. Passwords must be stored in encrypted form.
Only authenticated users should be able to access the dashboard and submit
observations.
- Dashboard Hub – The application must include a landing page with links to the
individual dashboards made by each group member.
- Community Dashboard pages – There must be an individual dashboard for each of the
different local authorities (each representing an individual student’s component). Each
student must develop one dashboard page displaying data fetched from their individual
microservices. Each local authority dashboard must display:
(i) the total number of observations submitted by citizens in that authority;
(ii) the five most recent observations, including key details (postcode,
measurements, and observations);
(iii) a leaderboard of top 3 contributors, ranked by points.
The developed solution should fulfil the following technical requirements:
- User authentication and authorisation must be developed in Java using SpringBoot
framework. An in-memory database must be used to manage user data, and all
passwords must be encrypted.
- User Interface (UI) web pages must be implemented in React using JavaScript.
KF7014 Advanced Programming
Page 8 of 20
- The React project should be built using Vite.
- The front-end UI design must be modular, with each student responsible for developing
one dashboard web page. The dashboard pages should use shared components
where appropriate.
- Data displayed in the front-end UI must be fetched from the RESTful APIs of the
microservices. Each dashboard page should fetch data from an individual student’s
API (not a single, aggregated API for the whole group).
- Error and exception handling must be implemented to prevent system failures and
provide meaningful error responses.
The developed solution must follow the following quality and best practices:
- Solution and projects should be well-structured, with clear separation between the
frontend and backend code.
- Functions should be used appropriately to support modularity.
- Code conventions for the group should be followed consistently. Professional code
styling and formatting should be followed.
- Appropriate code documentation and commenting should be provided.
Notes:
- The developed solution can de styled using CSS or Tailwind. UI templates should not
be used.
- The microservices made for the individual component can be modified or enhanced
during the group work. All modifications should be documented in the logbook.
Reflective Account
Each group must produce a short reflective account that must include:
- Legal, social, and ethical concerns – (~ 300 words) identify the legal, social, and ethical
issues related to the developed solution and associated data.
- Reflection on Agile method – (~ 300 words) describe the agile development method
adopted by the group and reflect how the agile principles were applied.
- Appendix 1 – Project plan (sprints, tasks and assignments) using any forms, tools or
templates adopted by the group.
- Appendix 2 – Logbook of group work (as detailed below).
- Appendix 3 – Peer assessment (as detailed below).
The report should be 600 words. The approximate length defined above in each section is for
guidance. You can also cite and include references to relevant external documentation or
resources using Harvard Format referencing style. More details about the requirements of the
report are listed below. The template provided on Blackboard must be used.
Appendix 2 – Logbook of group work
Each group should keep a logbook of their meetings and all communication. The logbook
should include at least date, attendees, meeting notes/discussion, allocated tasks, and
updates from each member. The logbook of group work should be maintained consistently
throughout the project and serve as a comprehensive record of the project activities, decisions,
and progress. The logbook should be accessible to all the group members and the module
leader (i.e. shared online).
The logbook shall facilitate feedback provision, lead to coaching, and help to manage the
group work more effectively toward the final product.
KF7014 Advanced Programming
Page 9 of 20
The logbook should be included as Appendix 2 in the Reflective Account file. You should use
the template provided on Blackboard.
Appendix 3 – Peer assessment
In peer assessment, the performance of each student in the group is graded by several criteria,
which measures your peers’ views of the quality of your work within the group. The peer
assessment criteria are appended in this document, and a template word file is provided on
Blackboard. The peer assessment mark will be calculated as an average of these criteria and
will be used to scale the group component mark of each student.
Each student must have a peer assessment form, and each form must be agreed and signed
(electronically signed, or printed, signed and scanned) by all the members of the group. Peer
assessment forms of all group members should be submitted as Appendix 3 in the Reflective
Account file. You should use the template provided on Blackboard.
Mechanism for submission
- one zip file (this MUST be a zip file, not any alternative, such as rar file) containing a
zipped copy of all the files of the development project (i.e. the complete running project
including database files, microservices and UI).
- one PDF file (this MUST be a PDF file, not any alternative, such as word file) of the
reflective account and appendices.
Files must be submitted using the corresponding link provided under Assignment Submission
in the Assessment and Submission area on Blackboard for this module by 13th January 2026
4pm, UK time.
Group Demonstration will be take place on 23rd January 2026 on-campus during the working
day. Schedule and location will be announced in due course on Blackboard.
Group demonstration
Each group must present their work via a 20-minutes live demonstration of the integrated
application, showcasing its functionality and the interaction between microservices. All the
members of the group must attend the session and present their own work, highlighting their
individual contributions to the group product.
The group demonstration must include a live demo of the running application and showcase
the application’s effectiveness in adhering to current software development best practices. It
should clearly explain how all the components have been implemented and outline the key
architecture and design decisions made during development. There is no predefined
presentation structure; however, groups must ensure that all the above points are covered
and that all implemented functionalities are demonstrated.
At the end of the demo, you will be asked about the Agile development method followed. This
will include: (i) team dynamics (the role of each member and how collaboration and
communication occurred within the team); and (ii) agile challenges (issues encountered during
the Agile process, how the team overcame these challenges, and what processes or
adjustments were implemented). Students are expected to answer thoughtfully, providing
specific details and examples.
The group demonstration will be recorded using Panopto to provide evidence for the internal
moderator and the external examiner. A copy will also be shared with the group via
Blackboard.