// Runs once at Jenkins startup (mounted into init.groovy.d).
// Forces the built-in (controller) executors to 0 so the controller only
// manages jobs/queues while all build work happens on the agent.
import jenkins.model.Jenkins

def j = Jenkins.get()
j.setNumExecutors(0)
println "[init] Built-in executors set to: ${j.numExecutors}"
