#!/bin/bash

echo "=========================================="
echo "  Pub/Sub System - Complete API Test"
echo "=========================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Test counter
PASSED=0
FAILED=0

# Function to test endpoint
test_endpoint() {
    local name="$1"
    local expected_status="$2"
    shift 2
    local cmd="$@"
    
    echo -n "Testing: $name ... "
    
    # Execute command and capture status code
    response=$(eval "$cmd" -o /tmp/response_body.txt -w "%{http_code}" -s)
    status_code="$response"
    body=$(cat /tmp/response_body.txt)
    
    if [ "$status_code" = "$expected_status" ]; then
        echo -e "${GREEN}✓ PASSED${NC} (HTTP $status_code)"
        echo "   Response: $body"
        ((PASSED++))
    else
        echo -e "${RED}✗ FAILED${NC} (Expected HTTP $expected_status, got $status_code)"
        echo "   Response: $body"
        ((FAILED++))
    fi
    echo ""
}

echo "=========================================="
echo "  REST API Tests"
echo "=========================================="
echo ""

# Test 1: Create Topic (Success)
test_endpoint \
    "Create Topic 'test-api-1' (Success)" \
    "201" \
    "curl -X POST http://localhost:8080/topics -H 'Content-Type: application/json' -d '{\"name\":\"test-api-1\"}'"

# Test 2: Create Topic (Conflict)
test_endpoint \
    "Create Topic 'test-api-1' (Conflict)" \
    "409" \
    "curl -X POST http://localhost:8080/topics -H 'Content-Type: application/json' -d '{\"name\":\"test-api-1\"}'"

# Test 3: Create Topic (Bad Request - Empty Name)
test_endpoint \
    "Create Topic with Empty Name (Bad Request)" \
    "400" \
    "curl -X POST http://localhost:8080/topics -H 'Content-Type: application/json' -d '{\"name\":\"\"}'"

# Test 4: Create Another Topic
test_endpoint \
    "Create Topic 'test-api-2' (Success)" \
    "201" \
    "curl -X POST http://localhost:8080/topics -H 'Content-Type: application/json' -d '{\"name\":\"test-api-2\"}'"

# Test 5: List Topics
test_endpoint \
    "List All Topics" \
    "200" \
    "curl -X GET http://localhost:8080/topics"

# Test 6: Health Check
test_endpoint \
    "Health Check" \
    "200" \
    "curl -X GET http://localhost:8080/health"

# Test 7: Statistics
test_endpoint \
    "Get Statistics" \
    "200" \
    "curl -X GET http://localhost:8080/stats"

# Test 8: Delete Topic (Success)
test_endpoint \
    "Delete Topic 'test-api-2' (Success)" \
    "200" \
    "curl -X DELETE http://localhost:8080/topics/test-api-2"

# Test 9: Delete Topic (Not Found)
test_endpoint \
    "Delete Non-Existent Topic (Not Found)" \
    "404" \
    "curl -X DELETE http://localhost:8080/topics/non-existent-topic"

# Test 10: Verify Topic Deleted
test_endpoint \
    "Verify Topics After Deletion" \
    "200" \
    "curl -X GET http://localhost:8080/topics"

# Cleanup
rm -f /tmp/response_body.txt

echo "=========================================="
echo "  Test Summary"
echo "=========================================="
echo ""
echo -e "${GREEN}Passed: $PASSED${NC}"
echo -e "${RED}Failed: $FAILED${NC}"
echo ""

if [ $FAILED -eq 0 ]; then
    echo -e "${GREEN}✓ All tests passed!${NC}"
    echo ""
    echo "=========================================="
    echo "  Next Steps"
    echo "=========================================="
    echo ""
    echo "1. Test WebSocket functionality:"
    echo "   Open http://localhost:8080 in your browser"
    echo ""
    echo "2. Test with multiple clients:"
    echo "   Open http://localhost:8080 in multiple tabs"
    echo ""
    echo "3. Test with wscat (CLI):"
    echo "   npm install -g wscat"
    echo "   wscat -c ws://localhost:8080/ws"
    echo ""
    echo "4. View complete API documentation:"
    echo "   cat API_DOCUMENTATION.md"
    echo ""
    exit 0
else
    echo -e "${RED}✗ Some tests failed. Please check the output above.${NC}"
    exit 1
fi
