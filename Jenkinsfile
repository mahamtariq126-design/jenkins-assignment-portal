// ======================================================================
// Jenkinsfile - CSC418 DevOps Assignment 3
// Runs on agent labelled "sp23-bcs-007-linux" (registration SP23-BCS-007)
// ======================================================================
pipeline {
    agent {
        label 'sp23-bcs-007-linux'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '30'))
        timeout(time: 20, unit: 'MINUTES')
    }

    environment {
        // The agent reaches the Windows host receiver through Docker Desktop's
        // special host.docker.internal name. Receiver listens on 0.0.0.0:5001.
        REPORT_RECEIVER_URL = 'http://host.docker.internal:5001'
        PYTHONDONTWRITEBYTECODE = '1'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Environment Check') {
            steps {
                sh '''
                    echo "============================================================"
                    echo "JOB_NAME      = ${JOB_NAME}"
                    echo "BUILD_NUMBER  = ${BUILD_NUMBER}"
                    echo "BUILD_URL     = ${BUILD_URL}"
                    echo "NODE_NAME     = ${NODE_NAME}"
                    echo "NODE_LABELS   = ${NODE_LABELS}"
                    echo "WORKSPACE     = ${WORKSPACE}"
                    hostname
                    echo "============================================================"
                '''
            }
        }

        stage('Install Dependencies') {
            steps {
                sh 'python3 -m pip install --quiet -r requirements.txt'
            }
        }

        stage('Test') {
            steps {
                script {
                    // Feed real build metadata into the pytest JSON report plugin.
                    env.REPORT_BRANCH = (env.GIT_BRANCH ?: 'unknown').replaceFirst(/^origin\//, '')
                    env.REPORT_COMMIT_SHA = env.GIT_COMMIT ?: 'unknown'
                    env.GITHUB_REPOSITORY = 'mahamtariq126-design/jenkins-assignment-portal'
                    env.GITHUB_RUN_ID = "jenkins-${env.BUILD_NUMBER}"
                    env.GITHUB_RUN_NUMBER = "${env.BUILD_NUMBER}"
                    env.GITHUB_RUN_ATTEMPT = '1'
                    env.GITHUB_WORKFLOW = 'Jenkins Pipeline - CSC418 Assignment 3'
                    env.GITHUB_EVENT_NAME = 'push'
                }
                // A failing test marks this stage and the build FAILED, but the
                // pipeline continues so the report is still generated, archived
                // and delivered.
                catchError(buildResult: 'FAILURE', stageResult: 'FAILURE') {
                    sh 'python3 -m pytest'
                }
            }
        }

        stage('Generate Report') {
            steps {
                sh '''
                    python3 -c "import json; d=json.load(open('reports/testreport.json')); s=d['summary']; \
print('TEST REPORT:', d['overall_result'], '| total=%d passed=%d failed=%d skipped=%d' % (s['total'], s['passed'], s['failed'], s['skipped'])); \
print('repository=%s branch=%s commit=%s run_id=%s' % (d['repository'], d['branch'], d['commit_sha'], d['run_id']))"
                '''
            }
        }

        stage('Archive Artifacts') {
            steps {
                archiveArtifacts artifacts: 'reports/testreport.json',
                                 fingerprint: true,
                                 allowEmptyArchive: true
            }
        }

        stage('Send Report') {
            steps {
                withCredentials([string(credentialsId: 'sp23-bcs-007-report-token',
                                        variable: 'REPORT_TOKEN')]) {
                    sh 'python3 scripts/send_report.py reports/testreport.json --strict'
                }
            }
        }
    }

    post {
        always {
            echo "Pipeline finished on ${env.NODE_NAME} with result: ${currentBuild.currentResult}"
        }
    }
}
